package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

const val TAG_SIT = "SitChyba"

suspend inline fun <T> bezpecneVolani(crossinline blok: suspend () -> T): VysledekSite<T> =
    try {
        VysledekSite.Uspech(blok())
    } catch (e: CancellationException) {
        throw e
    } catch (e: UnknownHostException) {
        Log.w(TAG_SIT, "BEZ_PRIPOJENI (UnknownHostException): ${e.message}", e)
        VysledekSite.Chyba(duvod = DuvodSelhani.BEZ_PRIPOJENI)
    } catch (e: ConnectException) {
        Log.w(TAG_SIT, "BEZ_PRIPOJENI (ConnectException): ${e.message}", e)
        VysledekSite.Chyba(duvod = DuvodSelhani.BEZ_PRIPOJENI)
    } catch (e: SocketTimeoutException) {
        Log.w(TAG_SIT, "SERVER_NEODPOVIDA (SocketTimeoutException): ${e.message}", e)
        VysledekSite.Chyba(duvod = DuvodSelhani.SERVER_NEODPOVIDA)
    } catch (e: HttpException) {
        val kod = e.code()
        val duvod = when (kod) {
            429 -> DuvodSelhani.PRILIS_MNOHO_DOTAZU
            in 400..499 -> DuvodSelhani.CHYBA_POZADAVKU
            else -> DuvodSelhani.CHYBA_SERVERU
        }
        Log.w(TAG_SIT, "$duvod (HTTP $kod): ${e.message()}", e)
        VysledekSite.Chyba(duvod = duvod, kodHttp = kod)
    } catch (e: SerializationException) {
        Log.w(TAG_SIT, "NEPLATNA_ODPOVED (SerializationException): ${e.message}", e)
        VysledekSite.Chyba(duvod = DuvodSelhani.NEPLATNA_ODPOVED)
    } catch (e: IOException) {
        Log.w(TAG_SIT, "JINA_CHYBA_SITE (IOException): ${e.message}", e)
        VysledekSite.Chyba(duvod = DuvodSelhani.JINA_CHYBA_SITE)
    }