import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.weatherapp.api.WeatherService
import com.example.weatherapp.api.toForecast
import com.example.weatherapp.api.toWeather
import com.example.weatherapp.db.fb.FBCity
import com.example.weatherapp.db.fb.FBDatabase
import com.example.weatherapp.db.fb.FBUser
import com.example.weatherapp.db.fb.toFBCity
import com.example.weatherapp.model.City
import com.example.weatherapp.model.User
import com.example.weatherapp.monitor.ForecastMonitor // Importe o ForecastMonitor
import com.example.weatherapp.ui.nav.BottomNavItem.Route
import com.google.android.gms.maps.model.LatLng

class MainViewModel(
    private val db: FBDatabase,
    internal val service: WeatherService,
    private val monitor: ForecastMonitor // Adicionado o parâmetro monitor
) : ViewModel(), FBDatabase.Listener {

    private val _cities = mutableStateMapOf<String, City>()
    val cities: List<City>
        get() = _cities.values.toList()

    private val _user = mutableStateOf<User?>(null)
    val user: User? get() = _user.value

    private var _city = mutableStateOf<City?>(null)
    var city: City?
        get() = _city.value
        set(tmp) { _city.value = tmp?.copy() }

    private var _page = mutableStateOf<Route>(Route.Home)
    var page: Route
        get() = _page.value
        set(tmp) { _page.value = tmp }

    init {
        db.setListener(this)
    }

    fun remove(city: City) {
        db.remove(city.toFBCity())
        // A lógica de cancelamento do monitor agora está em onCityRemoved,
        // que é chamado pelo FBDatabase.Listener após a remoção do DB.
    }

    fun update(city: City) {
        db.update(city.toFBCity())

    }

    fun add(name: String) {
        service.getLocation(name) { lat, lng ->
            if (lat != null && lng != null) {
                // isMonitored será false por padrão no construtor de City
                db.add(City(name = name, location = LatLng(lat, lng)).toFBCity())
            }
        }
    }

    fun add(location: LatLng) {
        service.getName(location.latitude, location.longitude) { name ->
            if (name != null) {
                db.add(City(name = name, location = location).toFBCity())
            }
        }
    }

    fun add(name: String, location: LatLng? = null) {
        db.add(City(name = name, location = location).toFBCity())
    }

    override fun onUserLoaded(user: FBUser) {
        _user.value = user.toUser()
        // Após o usuário ser carregado, e as cidades serem potencialmente carregadas pelo listener,
        // podemos querer iterar sobre as cidades e garantir que o monitor está atualizado para cada uma.
        // No entanto, onCityAdded/onCityUpdated já cuidam disso individualmente.
    }

    override fun onUserSignOut() {
        monitor.cancelAll() // Cancela todos os workers e notificações
        _cities.clear()
        _city.value = null
        _user.value = null // Limpa o usuário também
    }

    override fun onCityAdded(fbCity: FBCity) {
        val newCity = fbCity.toCity()
        _cities[newCity.name!!] = newCity
        monitor.updateCity(newCity) // Cria ou cancela worker baseado em newCity.isMonitored
    }

    override fun onCityUpdated(fbCity: FBCity) {
        val oldCityData = _cities[fbCity.name]
        val updatedCity = fbCity.toCity().copy(
            weather = oldCityData?.weather,
            forecast = oldCityData?.forecast
        )
        // A ordem aqui é importante: primeiro atualize o estado local
        _cities.remove(fbCity.name)
        _cities[updatedCity.name!!] = updatedCity

        // Depois, atualize o monitor com base no estado mais recente da cidade
        monitor.updateCity(updatedCity)

        // Finalmente, atualize a cidade selecionada se for o caso
        if (_city.value?.name == updatedCity.name) {
            _city.value = updatedCity // Usa a instância atualizada
        }
    }

    override fun onCityRemoved(fbCity: FBCity) {
        val removedCity = fbCity.toCity() // Converte para City para ter acesso a 'name' e 'isMonitored'
        _cities.remove(removedCity.name)
        // A especificação de ForecastMonitor.cancelCity é que ela cancela com base no nome.
        // Não precisamos nos preocupar com o estado isMonitored aqui para cancelamento.
        monitor.cancelCity(removedCity)

        // Verifica se a cidade removida é a cidade selecionada
        if (_city.value?.name == removedCity.name) {
            _city.value = null
        }
    }

    fun loadWeather(name: String) {
        _cities[name]?.let { currentCity ->
            service.getWeather(name) { apiWeather ->
                val newCity = currentCity.copy(weather = apiWeather?.toWeather())
                _cities[name] = newCity // Atualiza no mapa
                if (_city.value?.name == name) { // Atualiza a cidade selecionada se for a mesma
                    _city.value = newCity
                }
            }
        }
    }

    fun loadForecast(name: String) {
        _cities[name]?.let { currentCity ->
            service.getForecast(name) { apiForecast ->
                val newCity = currentCity.copy(forecast = apiForecast?.toForecast())
                _cities[name] = newCity // Atualiza no mapa
                if (_city.value?.name == name) { // Atualiza a cidade selecionada se for a mesma
                    city = newCity // Usando o setter para garantir consistência se houver lógica nele
                }
            }
        }
    }

    fun loadBitmap(name: String) {
        _cities[name]?.let { currentCity ->
            currentCity.weather?.imgUrl?.let { imgUrl ->
                service.getBitmap(imgUrl) { bitmap ->
                    val newCity = currentCity.copy(
                        weather = currentCity.weather?.copy(
                            bitmap = bitmap
                        )
                    )
                    _cities[name] = newCity // Atualiza no mapa
                    if (_city.value?.name == name) { // Atualiza a cidade selecionada se for a mesma
                        _city.value = newCity
                    }
                }
            }
        }
    }
}
