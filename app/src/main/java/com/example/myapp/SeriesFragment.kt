package com.example.myapp

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsManager
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions

/**
 * A simple [Fragment] subclass.
 * Use the [SeriesFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class  SeriesFragment : Fragment() {
    private var edpda: EditText? = null
    private var edpinpda: EditText? = null
    private var iccidini: EditText? = null
    private var iccidfin: EditText? = null
    private var btngenerar: Button? = null
    private var btnlimpiar: Button? = null
    private var btnactivar: Button? = null
    private var txtgenerador: TextView? = null
    private var validar_simi: TextView? = null
    private var siminicial: ImageButton? = null
    private var simfinal: ImageButton? = null
    private var spiner_cntd: Spinner? = null


    // TODO: Rename and change types of parameters
    private var mParam1: String? = null
    private var mParam2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (arguments != null) {
            mParam1 = arguments!!.getString(ARG_PARAM1)
            mParam2 = arguments!!.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista_generador = inflater.inflate(R.layout.fragment_series, container, false)
        edpda = vista_generador.findViewById<View>(R.id.edtPDA) as EditText
        edpinpda = vista_generador.findViewById<View>(R.id.edtPIN) as EditText
        iccidini = vista_generador.findViewById<View>(R.id.simSerieIni) as EditText
        iccidfin = vista_generador.findViewById<View>(R.id.iccidFin) as EditText
        btngenerar = vista_generador.findViewById<View>(R.id.btgenerar) as Button
        btnlimpiar = vista_generador.findViewById<View>(R.id.limpiarcampos) as Button
        btnactivar = vista_generador.findViewById<View>(R.id.btactivar) as Button
        siminicial = vista_generador.findViewById<View>(R.id.btscansimini) as ImageButton
        simfinal = vista_generador.findViewById<View>(R.id.btscansimfin) as ImageButton
        spiner_cntd = vista_generador.findViewById<View>(R.id.spinner_sim) as Spinner

        txtgenerador = vista_generador.findViewById<View>(R.id.IccidGenerados) as TextView
        validar_simi = vista_generador.findViewById<View>(R.id.icc_fin_valida) as TextView
        txtgenerador!!.movementMethod = ScrollingMovementMethod()


        val cantidad = arrayOf("5", "10", "15", "20", "25", "30", "35", "40", "45", "50")
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_serie_sim, cantidad)
        spiner_cntd!!.adapter = adapter

        verificarpermiso()

        // inicio scan sim inicial
        siminicial!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                sim_scanin.launch(ScanOptions() as Nothing?)
            }

            //iniciar el launch
            private val sim_scanin: ActivityResultLauncher<*> = registerForActivityResult(
                ScanContract()
            ) { result: ScanIntentResult ->
                if (result.contents == null) {
                    Toast.makeText(context, "Escaneo Cancelado", Toast.LENGTH_SHORT).show()
                } else {
                    iccidini!!.setText(result.contents.toString())
                }
            }

            //fin del launch
            //scan Options
            private fun sim_scanin() {
                val options = ScanOptions()
                options.setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
                options.setPrompt("Escanear SIM TIGO")
                options.setCameraId(0)
                options.setBeepEnabled(true)
                options.setOrientationLocked(false)
                options.setBarcodeImageEnabled(true)
                sim_scanin.launch(options as Nothing?)
            } //fin san Options
        }) //fin scan sim inicial

        // inicio scan sim final
        simfinal!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                sim_scanfin.launch(ScanOptions() as Nothing?)
            }

            //iniciar el launch
            private val sim_scanfin: ActivityResultLauncher<*> = registerForActivityResult(
                ScanContract()
            ) { result: ScanIntentResult ->
                if (result.contents == null) {
                    Toast.makeText(context, "Escaneo Cancelado", Toast.LENGTH_SHORT).show()
                } else {
                    iccidfin!!.setText(result.contents.toString())
                }
            }

            //fin del launch
            //scan Options
            private fun sim_scanin() {
                val options = ScanOptions()
                options.setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
                options.setPrompt("Escanear SIM TIGO")
                options.setCameraId(0)
                options.setBeepEnabled(true)
                options.setOrientationLocked(false)
                options.setBarcodeImageEnabled(true)
                sim_scanfin.launch(options as Nothing?)
            } //fin san Options
        }) // fin scan sim final

        btnlimpiar!!.setOnClickListener {
            edpda!!.setText("")
            edpinpda!!.setText("")
            iccidini!!.setText("")
            iccidfin!!.setText("")
            txtgenerador!!.text = ""
            validar_simi!!.text = ""
            spiner_cntd!!.setSelection(0)
        } //fin btn limpiar

        //btngenerar
        btngenerar!!.setOnClickListener {
            //onclic
            if (iccidini!!.length() == 0) { //primer_if
                iccidini!!.error = "Este campo esta vacío"
            } else {
                var cant_sim = 0
                val serie_iccid = iccidini!!.text.toString().trim { it <= ' ' }
                val corte1 = serie_iccid.substring(0, 10)
                val captura = serie_iccid.substring(10, 15)
                var txt_gen = ""
                var union1 = ""
                val union2 = ""
                var union3 = ""

                if (serie_iccid.length == 19) {
                    val unidad_icc = serie_iccid.substring(18)
                    var unid_icc = unidad_icc.toInt()
                    val decena_icc = serie_iccid.substring(17, 18)
                    var decen_icc = decena_icc.toInt()
                    val centena_icc = serie_iccid.substring(16, 17)
                    var centen_icc = centena_icc.toInt()
                    val miles_icc = serie_iccid.substring(15, 16)
                    var milis_icc = miles_icc.toInt()
                    val str_ini_sim = centena_icc + decena_icc + unidad_icc
                    val icc_ini = str_ini_sim.toInt()
                    val cantstring = spiner_cntd!!.selectedItem.toString()
                    cant_sim = cantstring.toInt()

                    txtgenerador!!.append("$serie_iccid Simcard generado con éxito\n")
                    for (i in 2..cant_sim) { //inicio for
                        if (decen_icc == 4) { //inicio condcional3
                            if ((unid_icc == 0) || (unid_icc == 1) || (unid_icc == 2)) { //condicional 4
                                unid_icc = unid_icc + 10
                                unid_icc = unid_icc - 3
                                decen_icc = decen_icc + 1
                                centen_icc = centen_icc
                                milis_icc = milis_icc
                                txt_gen =
                                    milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                            } else {
                                unid_icc = unid_icc - 3
                                decen_icc = decen_icc + 1
                                centen_icc = centen_icc
                                milis_icc = milis_icc
                                txt_gen =
                                    milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                            } // fin condicoional 4
                        } else {
                            if ((unid_icc == 0) || (unid_icc == 1)) { //condicional 5
                                unid_icc = unid_icc + 10
                                unid_icc = unid_icc - 2
                                if (decen_icc == 9) { //condicional 6
                                    decen_icc = 0
                                    if (centen_icc == 9) { //condicional 7
                                        Toast.makeText(
                                            context,
                                            "Iccid fuera de rango",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        iccidini!!.setText("")
                                        txtgenerador!!.text = ""
                                    } else {
                                        centen_icc = centen_icc + 1
                                        milis_icc = milis_icc
                                        txt_gen =
                                            milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                    } //fin condicional 7
                                } else {
                                    decen_icc = decen_icc + 1
                                    centen_icc = centen_icc
                                    milis_icc = milis_icc
                                    txt_gen =
                                        milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                } //fin condicional 6
                            } else {
                                unid_icc = unid_icc - 2
                                if (decen_icc == 9) { //condicional 7
                                    decen_icc = 0
                                    centen_icc = centen_icc + 1
                                    milis_icc = milis_icc
                                    txt_gen =
                                        milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                } else {
                                    decen_icc = decen_icc + 1
                                    centen_icc = centen_icc
                                    milis_icc = milis_icc
                                    txt_gen =
                                        milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                } //fin condicional 7
                            } //fin condicional 5
                        } //fin condicional 3

                        union1 = corte1 + captura + txt_gen
                        union3 = centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                        txtgenerador!!.append("$corte1$captura$txt_gen Simcard generado con éxito\n")
                    } //fin for

                    val union4 = union3.toInt()
                    if ((union4 >= 0) && (union4 <= 499) && (icc_ini >= 0) && (icc_ini <= 499)) {
                        validar_simi!!.text = union1
                    } else {
                        if ((union4 >= 500) && (union4 <= 999) && (icc_ini >= 500) && (icc_ini <= 999)) {
                            validar_simi!!.text = union1
                        } else {
                            Toast.makeText(
                                context,
                                "Ultimo Iccid Fuera de Rango",
                                Toast.LENGTH_SHORT
                            ).show()
                            txtgenerador!!.text = ""
                            validar_simi!!.text = ""
                            spiner_cntd!!.setSelection(0)
                        }
                    }
                } else {
                    Toast.makeText(context, "Iccid Inválido", Toast.LENGTH_SHORT).show()
                }
            } //fin primerif
        } //finonclic
        //fin btngenerar

        //btnactivar
        btnactivar!!.setOnClickListener {
            if (edpda!!.length() == 0) {
                edpda!!.error = "Ingrese el Código Activador"
            }
            if (edpinpda!!.length() == 0) {
                edpinpda!!.error = "Ingrese el PIN"
            }
            if (iccidini!!.length() == 0) {
                iccidini!!.setText("Escanee el IccID Inicial")
            }
            if (iccidfin!!.length() == 0) {
                iccidfin!!.setText("Escanee el IccID Final")
            }
            if (txtgenerador!!.length() == 0) {
                Toast.makeText(context, "No ha Generado la Serie para Activar", Toast.LENGTH_SHORT)
                    .show()
            }
            if (edpda!!.length() != 0 && edpinpda!!.length() != 0 && iccidini!!.length() != 0 && iccidfin!!.length() != 0 && txtgenerador!!.length() != 0) {
                var canti_sim = 0
                val serie_iccid = iccidini!!.text.toString().trim { it <= ' ' }
                val serie_fin = iccidfin!!.text.toString().trim { it <= ' ' }
                val val_sim = validar_simi!!.text.toString().trim { it <= ' ' }
                val corte1 = serie_iccid.substring(0, 10)
                val corte2 = serie_iccid.substring(10, 19)
                val captura = serie_iccid.substring(10, 15)
                var txt_gen = ""
                val nro_sms = "475"
                val msj: String
                //condicional si 1
                if (serie_iccid.length == 19) {
                    val unidad_icc = serie_iccid.substring(18)
                    var unid_icc = unidad_icc.toInt()
                    val decena_icc = serie_iccid.substring(17, 18)
                    var decen_icc = decena_icc.toInt()
                    val centena_icc = serie_iccid.substring(16, 17)
                    var centen_icc = centena_icc.toInt()
                    val miles_icc = serie_iccid.substring(15, 16)
                    var milis_icc = miles_icc.toInt()
                    val cant_stri = spiner_cntd!!.selectedItem.toString()
                    canti_sim = cant_stri.toInt()
                    if (serie_fin == val_sim) {
                        msj = String.format(
                            "%s*%s*%s",
                            edpda!!.text.toString(),
                            corte2,
                            edpinpda!!.text.toString()
                        )
                        val smsmsj1 = SmsManager.getDefault()
                        smsmsj1.sendTextMessage(
                            nro_sms.toString(),
                            null,
                            msj.toString(),
                            null,
                            null
                        )
                        Toast.makeText(context, "Mensaje enviado: 1", Toast.LENGTH_SHORT).show()
                        try {
                            for (i in 2..canti_sim) { //inicio for
                                if (decen_icc == 4) { //inicio condcional3
                                    if ((unid_icc == 0) || (unid_icc == 1) || (unid_icc == 2)) { //condicional 4
                                        unid_icc = unid_icc + 10
                                        unid_icc = unid_icc - 3
                                        decen_icc = decen_icc + 1
                                        centen_icc = centen_icc
                                        milis_icc = milis_icc
                                        txt_gen =
                                            milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                    } else {
                                        unid_icc = unid_icc - 3
                                        decen_icc = decen_icc + 1
                                        centen_icc = centen_icc
                                        milis_icc = milis_icc
                                        txt_gen =
                                            milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                    } // fin condicoional 4
                                } else {
                                    if ((unid_icc == 0) || (unid_icc == 1)) { //condicional 5
                                        unid_icc = unid_icc + 10
                                        unid_icc = unid_icc - 2
                                        if (decen_icc == 9) { //condicional 6
                                            decen_icc = 0
                                            if (centen_icc == 9) { //condicional 7
                                                Toast.makeText(
                                                    context,
                                                    "Iccid fuera de rango",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                iccidini!!.setText("")
                                                txtgenerador!!.text = ""
                                            } else {
                                                centen_icc = centen_icc + 1
                                                milis_icc = milis_icc
                                                txt_gen =
                                                    milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                            } //fin condicional 7
                                        } else {
                                            decen_icc = decen_icc + 1
                                            centen_icc = centen_icc
                                            milis_icc = milis_icc
                                            txt_gen =
                                                milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                        } //fin condicional 6
                                    } else {
                                        unid_icc = unid_icc - 2
                                        if (decen_icc == 9) { //condicional 7
                                            decen_icc = 0
                                            centen_icc = centen_icc + 1
                                            milis_icc = milis_icc
                                            txt_gen =
                                                milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                        } else {
                                            decen_icc = decen_icc + 1
                                            centen_icc = centen_icc
                                            milis_icc = milis_icc
                                            txt_gen =
                                                milis_icc.toString() + centen_icc.toString() + decen_icc.toString() + unid_icc.toString()
                                        } //fin condicional 7
                                    } //fin condicional 5
                                } //fin condicional 3

                                val msj_text = captura + txt_gen
                                val msj_enviar = String.format(
                                    "%s*%s*%s",
                                    edpda!!.text.toString(),
                                    msj_text.toString(),
                                    edpinpda!!.text.toString()
                                )
                                val smsManager = SmsManager.getDefault()
                                Thread.sleep(4000)
                                smsManager.sendTextMessage(
                                    nro_sms.toString(),
                                    null,
                                    msj_enviar,
                                    null,
                                    null
                                )
                                Toast.makeText(context, "Mensaje enviado: $i", Toast.LENGTH_SHORT)
                                    .show()
                            } //fin for
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error al enviar", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "No puedes Activar, revisa el IccID",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(context, "IccId no coincide con el generado", Toast.LENGTH_SHORT)
                        .show()
                    edpda!!.setText("")
                    edpinpda!!.setText("")
                    iccidini!!.setText("")
                    iccidfin!!.setText("")
                    txtgenerador!!.text = ""
                }
            } else {
                Toast.makeText(context, "Existe campos vacíos", Toast.LENGTH_SHORT).show()
            } //fin condicional 1
        } //fin 0nclic


        return vista_generador
    } // oncreateevieww


    //permisos sms
    private fun verificarpermiso() {
        if (ActivityCompat.checkSelfPermission(
                context!!,
                Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                (context as Activity?)!!,
                arrayOf(Manifest.permission.SEND_SMS),
                1000
            )
        } else {
        }
    } //permisos sms

    companion object {
        // TODO: Rename parameter arguments, choose names that match
        // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
        private const val ARG_PARAM1 = "param1"
        private const val ARG_PARAM2 = "param2"

        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @return A new instance of fragment SeriesFragment.
         */
        // TODO: Rename and change types and number of parameters
        fun newInstance(): SeriesFragment {
            val args = Bundle()

            val fragment = SeriesFragment()
            fragment.arguments = args
            return fragment
        }
    }
}