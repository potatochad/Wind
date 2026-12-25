package com.productivity.wind.Screens.Task

import com.productivity.wind.Imports.Utils.Log.*
import com.productivity.wind.Imports.Utils.AppsAndDevice.*
import com.productivity.wind.Imports.Utils.String.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import kotlin.collections.*
import androidx.compose.material3.Text
import android.graphics.drawable.Drawable
import com.productivity.wind.*
import com.productivity.wind.Imports.*
import com.productivity.wind.Imports.Utils.*
import com.productivity.wind.Imports.UI_visible.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.*



@Composable
fun TagsTodo() {
    val tags = listOf(
        "Reminder", "Priority", "Notes", "Copy/Paste", "Work",
        "Personal", "Important", "Later", "Study", "Custom"
    )

    Column {
        Text(
            text = "Tags",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

		move(16)

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
			Box(
                    Mod
                        .clip(RoundedCornerShape(50))
                        .border(
                            2.dp,
                            if (selected) Color(0xFFD6A52E)
                            else Color.Gray,
                            RoundedCornerShape(50)
                        )
                        .background(
                            if (selected) Color(0xFF30291B)
                            else Color.Transparent
                        )
                        .space(24, 14),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tag,
                        color = if (selected) Color(0xFFFFD54F)
                        else Color.White,
                        fontSize = 16.sp
                    )
			}
            tags.forEachIndexed { index, tag ->
                val selected = index == 0

                Box(
                    Mod
                        .clip(RoundedCornerShape(50))
                        .border(
                            2.dp,
                            if (selected) Color(0xFFD6A52E)
                            else Color.Gray,
                            RoundedCornerShape(50)
                        )
                        .background(
                            if (selected) Color(0xFF30291B)
                            else Color.Transparent
                        )
                        .space(24, 14),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tag,
                        color = if (selected) Color(0xFFFFD54F)
                        else Color.White,
                        fontSize = 16.sp
                    )
                }
            }
        }

        move(12)

        Text(
            text = "* Golden tag significantly changes the todo.",
            color = Color.Gray,
            fontSize = 14.sp
        )
    }
}



object TskProp {
	
	@Composable
	fun PickApp(show: mStateBool = mState(yes), Do: DoStr ={}) {
		var appList by r<List<Pair<AppInfo, Drawable?>>>(emptyList())
		var loading by r(no)

		RunOnce {
			runHeavyTask(
				task = {
					getApps()
						.filter { it.pkg() != AppPkg }
						.map { app ->
							val icon = AppIcon(app.pkg())
							app to icon
						}
				},
				onResult = {
					appList = it
					loading = no
				}
			)
		}

		LazyPopup(
           show = show,
           showCancel = no,
           showConfirm = no,
           title = "Select App",
       ){
	    	Column(Mod.h(200).Yscroll()){
		    	appList.forEach{ (app, icon) ->
			    	LazzyRow(Mod.click {
			    		Do(app.name)
			    		show.it = no
			    	}) {
			    		LazyImage(icon)
			    		move(10)
			    		Text(app.name.white())
			    	}
 		    	}
    		}
    	}
    }



	fun UpdateAppTsk(){
        Bar.apps.each {
            it.edit { it.nowTime = TodayAppUsage(it.pkg) }

            if (it.nowTime > it.doneTime - 1 && !it.done) {
                Bar.funTime += it.worth
                it.edit { done = yes }
                Vlog("${it.name} completed")
            }
        }
	}
}
	  

