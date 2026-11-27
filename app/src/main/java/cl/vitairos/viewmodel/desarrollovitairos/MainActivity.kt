
package cl.vitairos.viewmodel.desarrollovitairos
import cl.vitairos.viewmodel.desarrollovitairos.ui.theme.RegistroDuocTheme
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import cl.vitairos.navigation.AppNavigation

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            RegistroDuocTheme {
                AppNavigation()
            }
        }
    }
}
