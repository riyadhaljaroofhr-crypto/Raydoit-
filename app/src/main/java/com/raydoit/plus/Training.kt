package com.raydoit.plus

data class Exercise(val name:String,val primary:String,val secondary:String)
data class Split(val name:String,val exercises:List<Exercise>,val counts:List<Int>)
private fun e(n:String,p:String,s:String)=Exercise(n,p,s)
private val bench=e("Barbell Bench Press","Chest","Triceps, front delts")
private val incline=e("Incline Dumbbell Press","Upper chest","Triceps, front delts")
private val curl=e("Barbell Curl","Biceps","Forearms")
private val hammer=e("Hammer Curl","Brachialis","Biceps, forearms")
private val cableCurl=e("Cable Curl","Biceps","Forearms")
private val pushdown=e("Triceps Pushdown","Triceps","Forearms")
private val overhead=e("Overhead Triceps Extension","Triceps long head","Forearms")
private val single=e("Single Arm Pushdown","Triceps","Forearms")
val levels=listOf("ALL IN","MIDDLE","LOW ENERGY")
val splits=listOf(
 Split("Chest & Biceps",listOf(bench,incline,curl,e("Cable Fly","Chest","Front delts"),hammer,e("Machine Chest Press","Chest","Triceps, front delts"),cableCurl),listOf(7,5,3)),
 Split("Back & Triceps",listOf(e("Lat Pulldown","Lats","Biceps, upper back"),e("Seated Cable Row","Mid back","Lats, biceps"),pushdown,e("Chest Supported Row","Upper back","Rear delts, biceps"),overhead,e("Straight Arm Pulldown","Lats","Teres major"),single),listOf(7,5,3)),
 Split("Shoulder Day",listOf(e("Dumbbell Shoulder Press","Front delts","Side delts, triceps"),e("Lateral Raise","Side delts","Upper traps"),e("Reverse Pec Deck","Rear delts","Upper back"),e("Cable Lateral Raise","Side delts","Upper traps"),e("Face Pull","Rear delts","Rotator cuff, traps")),listOf(5,4,2)),
 Split("Leg Day",listOf(e("Leg Press","Quadriceps","Glutes"),e("Romanian Deadlift","Hamstrings","Glutes, spinal erectors"),e("Seated Leg Curl","Hamstrings","Calves"),e("Standing Calf Raise","Gastrocnemius","Soleus"),e("Leg Extension","Quadriceps",""),e("Split Squat","Quadriceps, glutes","Adductors, core")),listOf(6,4,3)),
 Split("Arms Day",listOf(curl,pushdown,hammer,overhead,cableCurl,single),listOf(6,4,2))
)
val coreExercises=listOf(e("Plank","Core","Shoulders, glutes"),e("Dead Bug","Deep abdominals","Hip flexors"),e("Cable Crunch","Rectus abdominis","Obliques"),e("Side Plank","Obliques","Glutes, shoulders"))
