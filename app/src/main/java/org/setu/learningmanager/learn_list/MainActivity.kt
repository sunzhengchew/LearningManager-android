package org.setu.learningmanager.learn_list

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.setu.learningmanager.AppData
import org.setu.learningmanager.R
import org.setu.learningmanager.subject.SubjectListActivity
import org.setu.learningmanager.location.StudyLocationMapActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.os.SystemClock //for extend the splash screen time
import org.setu.learningmanager.auth.AuthActivity
import org.setu.learningmanager.auth.AuthStore
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        if (AuthStore(this).currentUserId == null) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }
        //No saved login → show AuthActivity.
        //Saved login exists → continue loading your home screen.
        enableEdgeToEdge()
        val splashStart = SystemClock.elapsedRealtime()

        splashScreen.setKeepOnScreenCondition {
            SystemClock.elapsedRealtime() - splashStart < 2000L //splash screen timing
        }

        setContentView(R.layout.activity_main)
        AppData.initialize(this)

        findViewById<Button>(R.id.signOutButton).setOnClickListener {
            AuthStore(this).signOut()

            val intent = Intent(this, AuthActivity::class.java)

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }

        val root = findViewById<View>(R.id.main)

        val leftPadding = root.paddingLeft
        val topPadding = root.paddingTop
        val rightPadding = root.paddingRight
        val bottomPadding = root.paddingBottom


        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(
                leftPadding + systemBars.left,
                topPadding + systemBars.top,
                rightPadding + systemBars.right,
                bottomPadding + systemBars.bottom
            )

            insets
        }

        val viewSubjectsButton =
            findViewById<Button>(R.id.viewSubjectsButton)


        viewSubjectsButton.setOnClickListener {
            startActivity(
                Intent(this, SubjectListActivity::class.java)
            )
        }

        findViewById<Button>(R.id.studyLocationsButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, StudyLocationMapActivity::class.java)
                )
            }
    }
}
