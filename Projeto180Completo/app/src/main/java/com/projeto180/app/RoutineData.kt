package com.projeto180.app

data class RoutineTask(
    val time: String,
    val title: String,
    val detail: String,
    val reason: String
)

data class Exercise(
    val name: String,
    val sets: String,
    val note: String = ""
)

data class Workout(
    val code: String,
    val focus: String,
    val exercises: List<Exercise>
)

object RoutineData {
    val tasks = listOf(
        RoutineTask("04:00", "ACORDAR", "Beber um copão de água. Não pegar no celular.", "Começar o dia com intenção e proteger sua atenção."),
        RoutineTask("04:05", "MEDITAÇÃO E CADERNO", "Meditar, escrever e definir as metas do dia.", "Treinar foco, clareza e autocontrole."),
        RoutineTask("04:30", "HIGIENE PESSOAL", "Banheiro, banho e preparação.", "Começar o dia preparado. Banho frio é opcional; não precisa passar frio para provar disciplina."),
        RoutineTask("05:00", "PRIMEIRA REFEIÇÃO", "Hipercalórico com leite.", "Ajudar a atingir a energia necessária para seu objetivo de ganho de massa."),
        RoutineTask("05:30", "SAIR DE CASA", "Preparar-se para o deslocamento.", "Chegar ao trabalho com tranquilidade."),
        RoutineTask("07:00", "INÍCIO DO TRABALHO", "Trabalho até 16:30.", "Construir resultados profissionais com constância."),
        RoutineTask("08:30", "CAFÉ DA MANHÃ", "3 ovos, 3 pães, queijo e iogurte.", "Fornecer energia e proteína para o expediente."),
        RoutineTask("12:00", "ALMOÇO", "Arroz, feijão, frango ou peixe, batata-doce, cenoura, alface e tomate. Ômega-3 conforme o rótulo/orientação.", "Refeição completa para sustentar o trabalho e a recuperação."),
        RoutineTask("15:00", "VITAMINA REFORÇADA", "Bater maçã, banana, leite, iogurte, whey e amendoim.", "Facilitar o consumo de calorias e proteína antes do treino."),
        RoutineTask("16:30", "FIM DO TRABALHO", "Encerrar o expediente e organizar a ida à academia.", "Fazer a transição do trabalho para o treino."),
        RoutineTask("17:30", "ACADEMIA OU RECUPERAÇÃO", "Treino conforme a divisão A–E; respeitar o dia de descanso.", "Desenvolver força e massa muscular com técnica, progressão e recuperação."),
        RoutineTask("19:00", "JANTAR", "Refeição variada com proteína, carboidrato e vegetais.", "Fornecer nutrientes para recuperação após o dia e o treino."),
        RoutineTask("20:00", "ÚLTIMO LANCHE", "Fruta, leite ou iogurte, conforme a fome.", "Completar a alimentação sem precisar comer à força."),
        RoutineTask("20:30", "DESACELERAR E DORMIR", "Celular longe da cama, quarto escuro e descanso.", "Dormir 7h30 até as 04:00; se possível, antecipar para chegar perto de 8 horas.")
    )

    val workouts = listOf(
        Workout("A", "Costas, bíceps, ombro posterior e abdômen", listOf(
            Exercise("Puxada triângulo neutra", "3–4 séries"),
            Exercise("Crucifixo inverso pec deck", "3 séries"),
            Exercise("Remada baixa triângulo", "3–4 séries"),
            Exercise("Remada curvada supinada", "3 séries"),
            Exercise("Face pull", "3 séries"),
            Exercise("Rosca 21", "2–3 séries"),
            Exercise("Rosca martelo", "3 séries"),
            Exercise("Rosca Scott", "3 séries"),
            Exercise("Oblíquo toque nos pés", "3 séries")
        )),
        Workout("B", "Pernas", listOf(
            Exercise("Cadeira extensora", "3–4 séries"),
            Exercise("Agachamento com barra", "3–4 séries"),
            Exercise("Afundo", "3 séries"),
            Exercise("Cadeira adutora", "2–3 séries", "Controlar carga e amplitude; não treinar até dor incapacitante."),
            Exercise("Leg press 45°", "3–4 séries"),
            Exercise("Agachamento isométrico na parede", "2 séries"),
            Exercise("Elevação pélvica na máquina", "3 séries"),
            Exercise("Panturrilha", "3–4 séries"),
            Exercise("Abdominal infra", "3 séries")
        )),
        Workout("C", "Ombros e trapézio", listOf(
            Exercise("Elevação lateral", "3–4 séries"),
            Exercise("Desenvolvimento na máquina", "3 séries"),
            Exercise("Elevação frontal", "2–3 séries"),
            Exercise("Encolhimento", "3 séries"),
            Exercise("Remada alta", "2–3 séries", "Usar amplitude confortável e sem dor."),
            Exercise("Desenvolvimento Arnold", "2–3 séries"),
            Exercise("Abdominal supra", "3 séries"),
            Exercise("Canivete", "3 séries")
        )),
        Workout("D", "Pernas — posterior e glúteos", listOf(
            Exercise("Flexora unilateral", "3–4 séries"),
            Exercise("Avanço", "3 séries"),
            Exercise("Cadeira abdutora", "3 séries"),
            Exercise("Levantamento terra romeno (alternativa ao bom dia)", "3 séries", "Manter coluna neutra e carga controlada."),
            Exercise("Coice de glúteo na polia (alternativa ao graviton)", "3 séries"),
            Exercise("Tibial", "3 séries"),
            Exercise("Toque nos pés", "3 séries")
        )),
        Workout("E", "Peito, costas e tríceps", listOf(
            Exercise("Supino reto", "3–4 séries"),
            Exercise("Pullover", "3 séries"),
            Exercise("Supino inclinado na máquina", "3 séries"),
            Exercise("Voador", "3 séries"),
            Exercise("Flexão no Smith", "2–3 séries"),
            Exercise("Tríceps coice na corda", "3 séries"),
            Exercise("Tríceps testa barra H", "3 séries"),
            Exercise("Tríceps francês", "2–3 séries"),
            Exercise("Giro russo", "3 séries")
        ))
    )

    // Segunda A, terça B, quarta C, quinta recuperação, sexta D, sábado E, domingo recuperação.
    fun workoutFor(dayOfWeek: Int): Workout? = when (dayOfWeek) {
        2 -> workouts[0]
        3 -> workouts[1]
        4 -> workouts[2]
        6 -> workouts[3]
        7 -> workouts[4]
        else -> null
    }

    val quotes = listOf(
        "A disciplina faz no silêncio o que a motivação promete em voz alta.",
        "Não precisa vencer o mês hoje. Precisa cumprir a próxima missão.",
        "Consistência supera intensidade sem direção.",
        "Seu futuro é construído pelas escolhas repetidas de hoje.",
        "Treine com inteligência. Trabalhe com propósito. Recupere-se sem culpa.",
        "A meta não é nunca falhar. É voltar ao plano com responsabilidade.",
        "Faça o básico muito bem feito, todos os dias."
    )
}
