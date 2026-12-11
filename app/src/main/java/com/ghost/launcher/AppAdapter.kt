package com.ghost.launcher
import android.content.pm.*; import android.graphics.*; import android.view.*; import android.widget.*; import androidx.recyclerview.widget.RecyclerView
class AppAdapter(val apps: List<ApplicationInfo>, val pm: PackageManager, val onClick:(ApplicationInfo)->Unit): RecyclerView.Adapter<AppAdapter.VH>(){
 class VH(v: View): RecyclerView.ViewHolder(v){ val icon: ImageView=v.findViewById(R.id.icon); val label: TextView=v.findViewById(R.id.label) }
 override fun onCreateViewHolder(p: ViewGroup, t:Int)=VH(LayoutInflater.from(p.context).inflate(R.layout.item_app,p,false))
 override fun getItemCount()=apps.size
 override fun onBindViewHolder(h:VH,pos:Int){ val app=apps[pos]; h.icon.setImageDrawable(pm.getApplicationIcon(app)); h.icon.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN); h.label.text=pm.getApplicationLabel(app).toString(); h.label.setTextColor(Color.WHITE); h.itemView.setOnClickListener{ onClick(app) } }
}
