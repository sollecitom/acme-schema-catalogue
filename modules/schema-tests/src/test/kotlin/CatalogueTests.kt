import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.PrepopulatedSchemaClient
import com.github.erosb.jsonsKema.SchemaClient
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.SchemaLoaderConfig
import org.apache.avro.SchemaParser
import org.junit.jupiter.api.Test
import java.io.File
import java.net.URI

class CatalogueTests {
    private val modules = File(System.getProperty("catalogue.modules"))

    @Test
    fun `each Avro catalogue resolves using only its published dependencies`() {
        val common = modules.resolve("avro/common")
        val consumers = modules.resolve("avro").listFiles().orEmpty().filter { it.isDirectory && it != common }
        for (consumer in consumers + common) {
            val parser = SchemaParser()
            val schemas = setOf(common, consumer).flatMap { module ->
                val files = module.resolve("src/main/resources").walkTopDown().filter { it.extension == "avsc" }.toList()
                check(files.isNotEmpty()) { "Missing Avro schemas in $module" }
                files.map { parser.parse(it) }
            }
            schemas.forEach { parser.resolve(it) }
        }
    }

    @Test
    fun `JSON schemas resolve offline within the published resources`() {
        val resources = modules.resolve("json/common/src/main/resources").canonicalFile
        val client = object : SchemaClient {
            override fun get(uri: URI): java.io.InputStream {
                require(uri.scheme == "mem" && uri.host == "input")
                val resource = resources.resolve(uri.path.removePrefix("/")).canonicalFile
                require(resource.toPath().startsWith(resources.toPath()))
                return resource.inputStream()
            }
        }
        val config = SchemaLoaderConfig(PrepopulatedSchemaClient(client), URI("mem://input"))
        val schemas = resources.walkTopDown().filter { it.extension == "json" }.toList()
        check(schemas.isNotEmpty())
        schemas.forEach { SchemaLoader(JsonParser(it.readText()).parse(), config).load() }
    }
}
