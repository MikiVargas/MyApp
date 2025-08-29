package com.example.myapp

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.KeyEvent
import android.view.View
import android.view.ViewTreeObserver
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen
import com.google.firebase.auth.FirebaseAuth

class Activity_Login : AppCompatActivity() {
    // appactivity
    var showContent: Boolean = false
    var editmail: EditText? = null
    var editpass: EditText? = null
    var btningresar: Button? = null
    var mAuth: FirebaseAuth? = null
    override fun onCreate(savedInstanceState: Bundle?) { //oncreate
        val splashScreen: SplashScreen = installSplashScreen.installSplashScreen(
            this
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        mAuth = FirebaseAuth.getInstance()
        editmail = findViewById(R.id.edmail)
        editpass = findViewById(R.id.edpass)
        btningresar = findViewById(R.id.btingresar)


        btningresar.setOnClickListener(object : View.OnClickListener {
            //btn listener
            override fun onClick(view: View) {
                val mailUser = editmail.getText().toString().trim { it <= ' ' }
                val passUser = editpass.getText().toString().trim { it <= ' ' }
                if (mailUser.isEmpty() && passUser.isEmpty()) {
                    Toast.makeText(this@Activity_Login, "Ingresar los datos", Toast.LENGTH_SHORT)
                        .show()
                } else {
                    loginUser(mailUser, passUser)
                }
            }

            private fun loginUser(mailUser: String, passUser: String) { //loginuser

                mAuth!!.signInWithEmailAndPassword(mailUser, passUser)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            finish()
                            startActivity(Intent(this@Activity_Login, MainActivity::class.java))
                            Toast.makeText(this@Activity_Login, "Bienvenido", Toast.LENGTH_SHORT)
                                .show()
                        } else {
                            Toast.makeText(this@Activity_Login, "Error", Toast.LENGTH_SHORT).show()
                        }
                    }.addOnFailureListener {
                    Toast.makeText(
                        this@Activity_Login,
                        "Error al iniciar Sesion",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } //loginuser_f
        }) //btn listener

        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (showContent) {
                    content.viewTreeObserver.removeOnPreDrawListener(this)
                }
                showContentAfterSomeTime()
                return false
            }

            private fun showContentAfterSomeTime() {
                Handler().postDelayed({ showContent = true }, 2000)
            }
        })
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            val alert = AlertDialog.Builder(this)
            alert.setMessage("¿Desea salir de la Aplicacion?")
                .setCancelable(false)
                .setPositiveButton("Si") { dialog: DialogInterface?, which: Int -> finish() }
                .setNegativeButton("No") { dialog: DialogInterface, which: Int -> dialog.cancel() }
            val Titulo = alert.create()
            Titulo.setTitle("Salida")
            Titulo.show()
        }
        return super.onKeyDown(keyCode, event)
    }
} //appactivity
