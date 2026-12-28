package com.projeto180.app

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(16, 17, 20)
    private val cardColor = Color.rgb(30, 32, 38)
    private val white = Color.WHITE
    private val muted = Color.rgb(180, 184, 193)
    private val red = Color.rgb(239, 68, 68)
    private lateinit var content: LinearLayout
    private lateinit var nav: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermission()
        showApp()
    }

    private fun showApp() {
        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 22, 18, 18)
            setBackgroundColor(bg)
        }
        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(4, 6, 4, 6)
            setBackgroundColor(Color.rgb(24, 25, 30))
        }
        outer.addView(nav, LinearLayout.LayoutParams(-1, -2))
        setContentView(outer)
        renderHome()
        renderNav()
    }

    private fun renderNav() {
        nav.removeAllViews()
        listOf("INÍCIO", "ROTINA", "TREINO", "EVOLUÇÃO", "AJUSTES").forEach { label ->
            val b = TextView(this).apply {
                text = label
                textSize = 9f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(if (label == "INÍCIO") red else muted)
                setPadding(7, 12, 7, 12)
                setOnClickListener {
                    when (label) {
                        "INÍCIO" -> renderHome()
                        "ROTINA" -> renderRoutine()
                        "TREINO" -> renderWorkout()
                        "EVOLUÇÃO" -> renderProgress()
                        "AJUSTES" -> renderSettings()
                    }
                    for (i in 0 until nav.childCount) (nav.getChildAt(i) as TextView).setTextColor(if ((nav.getChildAt(i) as TextView).text == label) red else muted)
                }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }

    private fun base(title: String, subtitle: String = "") {
        content.removeAllViews()
        content.addView(text("PROJETO 180", 12, red, true))
        content.addView(text(title, 27, white, true))
        if (subtitle.isNotBlank()) content.addView(text(subtitle, 12, muted, false))
        content.addView(space(16))
    }

    private fun renderHome() {
        base("Sua disciplina começa aqui", "CORPO • MENTE • TRABALHO • CONSISTÊNCIA")
        if (!Storage.isChallengeStarted(this)) {
            val start = card()
            start.addView(text("DESAFIO DE 180 DIAS", 18, white, true))
            start.addView(text("Inicie quando estiver pronto. A contagem começa hoje e fica salva neste aparelho.", 13, muted))
            start.addView(actionButton("INICIAR MEU DESAFIO") {
                Storage.startChallenge(this)
                renderHome()
            })
            content.addView(start)
        } else {
            val day = Storage.dayNumber(this)
            val progress = card()
            progress.addView(text("DIA $day DE 180", 25, white, true))
            val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 180
                progress = day
                progressTintList = android.content.res.ColorStateList.valueOf(red)
                progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.DKGRAY)
            }
            progress.addView(bar, LinearLayout.LayoutParams(-1, 12))
            progress.addView(text("${(day * 100 / 180)}% do desafio concluído", 12, muted))
            content.addView(progress)
        }

        val quoteIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % RoutineData.quotes.size
        val quote = card()
        quote.addView(text("MENTALIDADE DO DIA", 12, red, true))
        quote.addView(text("“${RoutineData.quotes[quoteIndex]}”", 18, white, true))
        content.addView(quote)

        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val completed = Storage.completedCount(this)
        stats.addView(statCard("$completed/${RoutineData.tasks.size}", "TAREFAS HOJE"), LinearLayout.LayoutParams(0, -2, 1f))
        stats.addView(spaceWidth(8))
        stats.addView(statCard("${Storage.dailyPercent(this)}%", "DISCIPLINA HOJE"), LinearLayout.LayoutParams(0, -2, 1f))
        content.addView(stats)
        content.addView(space(12))

        val next = RoutineData.tasks.firstOrNull { !Storage.taskDone(this, RoutineData.tasks.indexOf(it)) }
        val nextCard = card()
        nextCard.addView(text("PRÓXIMA MISSÃO", 12, red, true))
        if (next != null) {
            nextCard.addView(text("${next.time} • ${next.title}", 20, white, true))
            nextCard.addView(text(next.detail, 13, muted))
            nextCard.addView(text("POR QUÊ? ${next.reason}", 12, muted))
        } else {
            nextCard.addView(text("Você marcou todas as tarefas de hoje. Excelente consistência!", 16, white, true))
        }
        content.addView(nextCard)

        val todayWorkout = RoutineData.workoutFor(Calendar.getInstance().get(Calendar.DAY_OF_WEEK))
        val workoutCard = card()
        workoutCard.addView(text("TREINO DE HOJE", 12, red, true))
        if (todayWorkout == null) {
            workoutCard.addView(text("RECUPERAÇÃO", 20, white, true))
            workoutCard.addView(text("Hoje é dia de descanso programado. Recuperação também faz parte da evolução.", 13, muted))
        } else {
            workoutCard.addView(text("TREINO ${todayWorkout.code} — ${todayWorkout.focus}", 18, white, true))
            workoutCard.addView(text("${todayWorkout.exercises.size} exercícios programados. Abra a aba TREINO para acompanhar.", 13, muted))
        }
        content.addView(workoutCard)

        content.addView(actionButton("ABRIR CRONOGRAMA") { renderRoutine() })
    }

    private fun renderRoutine() {
        base("Cronograma diário", "Marque cada missão quando concluir. O progresso é salvo por dia.")
        RoutineData.tasks.forEachIndexed { index, task ->
            val c = card()
            val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            top.addView(text(task.time, 18, red, true), LinearLayout.LayoutParams(68, -2))
            val titleCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            titleCol.addView(text(task.title, 15, white, true))
            titleCol.addView(text(task.detail, 12, muted))
            top.addView(titleCol, LinearLayout.LayoutParams(0, -2, 1f))
            c.addView(top)
            c.addView(text("POR QUÊ? ${task.reason}", 12, muted))
            val check = CheckBox(this).apply {
                text = "Missão concluída"
                textSize = 12f
                setTextColor(white)
                buttonTintList = android.content.res.ColorStateList.valueOf(red)
                isChecked = Storage.taskDone(this@MainActivity, index)
                setOnCheckedChangeListener { _, checked ->
                    Storage.setTaskDone(this@MainActivity, index, checked)
                }
            }
            c.addView(check)
            content.addView(c)
        }
    }

    private fun renderWorkout() {
        base("Treinos A–E", "Divisão semanal sugerida. Ajuste cargas e volume à recuperação.")
        val dayNames = listOf("SEGUNDA", "TERÇA", "QUARTA", "QUINTA", "SEXTA", "SÁBADO", "DOMINGO")
        val codes = listOf("A", "B", "C", "RECUPERAÇÃO", "D", "E", "RECUPERAÇÃO")
        dayNames.forEachIndexed { idx, day ->
            val c = card()
            c.addView(text("$day • ${codes[idx]}", 15, red, true))
            val dayOfWeek = idx + 2
            val normalized = if (dayOfWeek > 7) 1 else dayOfWeek
            val workout = RoutineData.workoutFor(normalized)
            if (workout == null) {
                c.addView(text("Descanso ou atividade leve. Priorize sono, hidratação e alimentação.", 13, muted))
            } else {
                c.addView(text(workout.focus, 13, muted))
                workout.exercises.forEachIndexed { exIndex, ex ->
                    val cb = CheckBox(this).apply {
                        text = "${ex.name} (${ex.sets})"
                        textSize = 12f
                        setTextColor(white)
                        buttonTintList = android.content.res.ColorStateList.valueOf(red)
                        isChecked = Storage.exerciseDone(this@MainActivity, workout.code, exIndex)
                        setOnCheckedChangeListener { _, checked ->
                            Storage.setExerciseDone(this@MainActivity, workout.code, exIndex, checked)
                        }
                    }
                    c.addView(cb)
                    if (ex.note.isNotBlank()) c.addView(text("DICA: ${ex.note}", 11, muted))
                }
            }
            content.addView(c)
        }
        val note = card()
        note.addView(text("REGRAS DE TREINO", 15, white, true))
        note.addView(text("• Faça aquecimento e séries progressivas.\n• Termine as séries com técnica controlada; não é necessário falhar em tudo.\n• Aumente carga somente mantendo boa execução.\n• Dor aguda ou dor incapacitante não é meta: interrompa e ajuste.\n• O descanso de quinta e domingo protege sua recuperação.", 12, muted))
        content.addView(note)
    }

    private fun renderProgress() {
        base("Sua evolução", "Registre seu peso e acompanhe seu histórico.")
        val inputCard = card()
        inputCard.addView(text("PESO CORPORAL", 14, white, true))
        val input = EditText(this).apply {
            hint = "Ex.: 69,5 kg"
            setHintTextColor(Color.GRAY)
            setTextColor(white)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setPadding(12, 10, 12, 10)
            background = rounded(Color.rgb(45,47,54), 12)
        }
        inputCard.addView(input, LinearLayout.LayoutParams(-1, -2))
        inputCard.addView(actionButton("SALVAR PESO") {
            val value = input.text.toString()
            if (value.replace(",", ".").toFloatOrNull() == null) {
                toast("Digite um peso válido, por exemplo 69,5.")
            } else {
                Storage.saveWeight(this, value)
                toast("Peso salvo neste aparelho.")
                renderProgress()
            }
        })
        content.addView(inputCard)

        val disciplineHistory = card()
        disciplineHistory.addView(text("HISTÓRICO DE DISCIPLINA", 15, white, true))
        disciplineHistory.addView(text("Pontuação diária baseada nas tarefas que você marcou como concluídas.", 11, muted))
        Storage.recentDates(14).forEach { date ->
            val score = Storage.scoreForDate(this, date)
            disciplineHistory.addView(text("$date     $score%", 12, if (score >= 80) Color.rgb(120, 220, 145) else muted))
        }
        content.addView(disciplineHistory)

        val history = card()
        history.addView(text("HISTÓRICO DE PESO", 15, white, true))
        val weights = Storage.weights(this)
        if (weights.isEmpty()) history.addView(text("Nenhum registro ainda. Faça sua primeira pesagem.", 13, muted))
        else weights.forEach { (date, value) -> history.addView(text("$date     $value kg", 13, muted)) }
        content.addView(history)

        val tip = card()
        tip.addView(text("COMO ACOMPANHAR", 15, red, true))
        tip.addView(text("Pese-se em condições parecidas, de preferência pela manhã, após ir ao banheiro. Observe a tendência de várias semanas, não apenas um dia. O peso sozinho não mede ganho de músculo.", 12, muted))
        content.addView(tip)
    }

    private fun renderSettings() {
        base("Ajustes e lembretes", "Controle notificações e o início do desafio.")
        val alarms = card()
        alarms.addView(text("LEMBRETES DIÁRIOS", 16, white, true))
        alarms.addView(text(if (Storage.alarmsEnabled(this)) "Status: ATIVADOS" else "Status: DESATIVADOS", 13, muted))
        alarms.addView(actionButton("ATIVAR / REPROGRAMAR ALARMES") { enableAlarms() })
        alarms.addView(actionButton("DESATIVAR TODOS OS ALARMES") {
            AlarmScheduler.cancelAll(this)
            Storage.setAlarmsEnabled(this, false)
            toast("Todos os lembretes foram desativados.")
            renderSettings()
        })
        content.addView(alarms)

        val info = card()
        info.addView(text("HORÁRIOS PROGRAMADOS", 15, red, true))
        info.addView(text(RoutineData.tasks.joinToString("\n") { "${it.time} — ${it.title}" }, 12, muted))
        content.addView(info)

        val challenge = card()
        challenge.addView(text("DESAFIO DE 180 DIAS", 15, white, true))
        challenge.addView(text(if (Storage.isChallengeStarted(this)) "Iniciado em ${Storage.startDate(this)} • Dia ${Storage.dayNumber(this)}" else "Ainda não iniciado.", 12, muted))
        challenge.addView(actionButton("INICIAR / REINICIAR CONTAGEM") {
            Storage.startChallenge(this)
            toast("Contagem iniciada hoje.")
            renderSettings()
        })
        content.addView(challenge)

        val permissions = card()
        permissions.addView(text("PERMISSÕES DO ANDROID", 15, white, true))
        permissions.addView(text("Para receber os avisos, permita notificações. Em Android 12 ou superior, o sistema também pode solicitar autorização para alarmes exatos. Alguns aparelhos têm economia de bateria que pode atrasar notificações.", 12, muted))
        permissions.addView(actionButton("ABRIR CONFIGURAÇÕES DE ALARMES") {
            if (Build.VERSION.SDK_INT >= 31) {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            } else {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            }
        })
        content.addView(permissions)
    }

    private fun enableAlarms() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 301)
            toast("Permita notificações e toque em ativar novamente.")
            return
        }
        if (Build.VERSION.SDK_INT >= 31) {
            val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!am.canScheduleExactAlarms()) {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
                toast("Permita alarmes exatos e depois volte para ativar.")
                return
            }
        }
        Storage.setAlarmsEnabled(this, true)
        AlarmScheduler.scheduleAll(this)
        toast("Lembretes diários ativados.")
        renderSettings()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 300)
        }
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(15, 14, 15, 12)
        background = rounded(cardColor, 18)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 }
    }

    private fun statCard(value: String, caption: String): LinearLayout = card().apply {
        addView(text(value, 23, white, true))
        addView(text(caption, 10, muted, true))
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 3, 0, 5)
        }

    private fun actionButton(caption: String, action: () -> Unit): Button =
        Button(this).apply {
            text = caption
            textSize = 12f
            setTextColor(white)
            setBackgroundColor(Color.rgb(190, 42, 42))
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 }
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
        setStroke(1, Color.rgb(55, 58, 65))
    }

    private fun space(height: Int) = Space(this).apply { layoutParams = LinearLayout.LayoutParams(1, height) }
    private fun spaceWidth(width: Int) = Space(this).apply { layoutParams = LinearLayout.LayoutParams(width, 1) }
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
