package cz.utb.meteodenik.data

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

suspend inline fun <T> bezpecneVolani(crossinline blok: suspend () -> T): VysledekSite<T> =
    try {
        VysledekSite.Uspech(blok())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        VysledekSite.Chyba(duvod = DuvodSelhani.SERVER, kodHttp = e.code())
    } catch (e: IOException) {
        VysledekSite.Chyba(duvod = DuvodSelhani.BEZ_SITE)
    } catch (e: SerializationException) {
        VysledekSite.Chyba(duvod = DuvodSelhani.NEPLATNA_DATA)
    } catch (_: Exception) {
        VysledekSite.Chyba(duvod = DuvodSelhani.NEZNAMY)
    }
