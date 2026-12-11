package com.ghost.launcher
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.*
class MainActivity : Activity() {
 var isPanic=false; var entered=""; val PIN="1234"
 lateinit var recycler: RecyclerView; lateinit var panicView: View; lateinit var pinView: View; lateinit var dots: TextView; var downX=0f
 override fun onCreate(b: Bundle?){
  super.onCreate(b)
  try {
   requestWindowFeature(Window.FEATURE_NO_TITLE)
   window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
   setContentView(R.layout.activity_main)
   recycler=findViewById(R.id.recycler); panicView=findViewById(R.id.panicView); pinView=findViewById(R.id.pinView); dots=findViewById(R.id.dots)
   val pm=packageManager
   val apps=try { pm.getInstalledApplications(PackageManager.GET_META_DATA).filter{pm.getLaunchIntentForPackage(it.packageName)!=null}.sortedBy{it.loadLabel(pm).toString().lowercase()} } catch(e: Exception) { emptyList() }
   Toast.makeText(this, "Loaded ${apps.size} apps", Toast.LENGTH_SHORT).show()
   recycler.layoutManager=GridLayoutManager(this,4)
   recycler.adapter=AppAdapter(apps,pm){ pm.getLaunchIntentForPackage(it.packageName)?.let{startActivity(it)} }
   findViewById<View>(R.id.root).setOnTouchListener{_,e-> when(e.action){ MotionEvent.ACTION_DOWN->downX=e.x; MotionEvent.ACTION_UP->{ val dx=e.x-downX; if(!isPanic && dx<-120) enterPanic(); else if(isPanic && dx>120) pinView.visibility=View.VISIBLE } }; false }
   for(i in 0..9){ findViewById<Button>(resources.getIdentifier("btn"+i,"id",packageName))?.setOnClickListener{ onDigit(i.toString()) } }
   findViewById<Button>(R.id.btnClear)?.setOnClickListener{ entered=""; updateDots() }
  } catch(e: Exception) { Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show() }
 }
 fun enterPanic(){ isPanic=true; recycler.visibility=View.GONE; panicView.visibility=View.VISIBLE; pinView.visibility=View.GONE }
 fun onDigit(d:String){ if(entered.length<4){entered+=d; updateDots()}; if(entered.length==4){ if(entered==PIN){ isPanic=false; entered=""; panicView.visibility=View.GONE; pinView.visibility=View.GONE; recycler.visibility=View.VISIBLE } else { entered=""; updateDots(); pinView.visibility=View.GONE } } }
 fun updateDots(){ dots.text="●".repeat(entered.length)+"○".repeat(4-entered.length) }
 override fun onBackPressed(){ if(isPanic) return; super.onBackPressed() }
}
