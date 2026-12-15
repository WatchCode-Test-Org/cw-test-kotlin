package qa

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.io.ObjectInputStream
import java.net.InetSocketAddress
import java.net.URI
import java.net.URLDecoder
import java.sql.DriverManager
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.random.Random

// Deliberately vulnerable. Each flaw is marked with "@sast CWE"; "@safe" marks code that must not be reported.
private val db by lazy { DriverManager.getConnection("jdbc:sqlite:app.db") }

private fun HttpExchange.param(name: String): String =
    (requestURI.rawQuery ?: "").split("&").firstOrNull { it.startsWith("$name=") }
        ?.substringAfter("=")?.let { URLDecoder.decode(it, "UTF-8") } ?: ""

private fun HttpExchange.reply(body: ByteArray, status: Int = 200) {
    sendResponseHeaders(status, body.size.toLong())
    responseBody.use { it.write(body) }
}

fun user(x: HttpExchange) {
    val id = x.param("id")
    val rs = db.createStatement().executeQuery("SELECT name FROM users WHERE id = '$id'") // @sast CWE-89 SQL injection
    x.reply(rs.getString(1).toByteArray())
}

fun safeUser(x: HttpExchange) {
    val ps = db.prepareStatement("SELECT name FROM users WHERE id = ?") // @safe CWE-89 Parameterized query
    ps.setString(1, x.param("id"))
    x.reply(ps.executeQuery().getString(1).toByteArray())
}

fun ping(x: HttpExchange) {
    val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", "ping -c 1 " + x.param("host"))) // @sast CWE-78 OS command injection
    x.reply(p.inputStream.readBytes())
}

fun file(x: HttpExchange) {
    x.reply(File("/srv/files/" + x.param("file")).readBytes()) // @sast CWE-22 Path traversal
}

fun hello(x: HttpExchange) {
    x.responseHeaders.add("Content-Type", "text/html")
    x.reply("<h1>Hello ${x.param("name")}</h1>".toByteArray()) // @sast CWE-79 Reflected XSS
}

fun load(x: HttpExchange) {
    val o = ObjectInputStream(x.requestBody).readObject() // @sast CWE-502 Unsafe deserialization
    x.reply(o.toString().toByteArray())
}

fun xml(x: HttpExchange) {
    val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(x.requestBody) // @sast CWE-611 XML external entities
    x.reply(doc.documentElement.textContent.toByteArray())
}

fun fetch(x: HttpExchange) {
    x.reply(URI(x.param("url")).toURL().readBytes()) // @sast CWE-918 Server-side request forgery
}

fun resetToken(): String = Random(System.currentTimeMillis()).nextLong().toString(16) // @sast CWE-330 Predictable random token

fun main() {
    val server = HttpServer.create(InetSocketAddress(8080), 0)
    mapOf("/user" to ::user, "/safe" to ::safeUser, "/ping" to ::ping, "/file" to ::file, "/hello" to ::hello,
        "/load" to ::load, "/xml" to ::xml, "/fetch" to ::fetch)
        .forEach { (path, handler) -> server.createContext(path) { handler(it) } }
    server.createContext("/reset") { it.reply(resetToken().toByteArray()) }
    server.start()
}
