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
import org.setu.learningmanager.subject.SubjectAddEditActivity
import org.setu.learningmanager.subject.SubjectListActivity
import org.setu.learningmanager.location.StudyLocationMapActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.os.SystemClock //for extend the splash screen time
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val splashStart = SystemClock.elapsedRealtime()

        splashScreen.setKeepOnScreenCondition {
            SystemClock.elapsedRealtime() - splashStart < 1000L
        }

        setContentView(R.layout.activity_main)
        AppData.initialize(this)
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

        val addSubjectButton =
            findViewById<Button>(R.id.addSubjectButton)

        viewSubjectsButton.setOnClickListener {
            startActivity(
                Intent(this, SubjectListActivity::class.java)
            )
        }

        addSubjectButton.setOnClickListener {
            startActivity(
                Intent(this, SubjectAddEditActivity::class.java)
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
