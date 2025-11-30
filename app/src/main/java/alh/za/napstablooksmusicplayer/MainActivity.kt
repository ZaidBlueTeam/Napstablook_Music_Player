package alh.za.napstablooksmusicplayer

import alh.za.napstablooksmusicplayer.services.MusicService
import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import alh.za.napstablooksmusicplayer.ui.theme.NapstablooksMusicPlayerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NapstablooksMusicPlayerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MusicPlayerScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MusicPlayerControls(
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onLoop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row {
            Button(onClick = onPlay) {
                Text(text = "Play")
            }
            Button(onClick = onPause) {
                Text(text = "Pause")
            }
            Button(onClick = onLoop) {
                Text(text = "Loop")
            }
        }
    }
}

@Composable
fun MusicPlayerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Request notification permission on Android 13+.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { /* isGranted -> App will continue to work even if permission is denied. */ }

        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val sessionToken = remember {
        SessionToken(context, ComponentName(context, MusicService::class.java))
    }

    val controllerFuture = remember {
        MediaController.Builder(context, sessionToken).buildAsync()
    }

    var mediaController by remember {
        mutableStateOf<MediaController?>(null)
    }

    DisposableEffect(controllerFuture) {
        val listener = {
            mediaController = controllerFuture.get()
        }
        controllerFuture.addListener(listener, MoreExecutors.directExecutor())

        onDispose {
            mediaController?.release()
        }
    }

    MusicPlayerControls(
        onPlay = {
            mediaController?.let {
                val mediaItem = MediaItem.fromUri("android.resource://${context.packageName}/${R.raw.music}")
                it.setMediaItem(mediaItem)
                it.prepare()
                it.play()
            }
        },
        onPause = {
            mediaController?.pause()
        },
        onLoop = {
            mediaController?.let {
                it.repeatMode = if (it.repeatMode == Player.REPEAT_MODE_ONE) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE
            }
        },
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun MusicPlayerScreenPreview() {
    NapstablooksMusicPlayerTheme {
        MusicPlayerControls(onPlay = {}, onPause = {}, onLoop = {})
    }
}
