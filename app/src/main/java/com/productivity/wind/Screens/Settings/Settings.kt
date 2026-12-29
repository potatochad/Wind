package com.productivity.wind.Screens.Settings

import com.productivity.wind.Imports.Utils.SaveData.List.*
import com.productivity.wind.Imports.Utils.Log.*
import com.productivity.wind.Imports.Utils.SaveData.*
import com.productivity.wind.Imports.Utils.AppsAndDevice.*
import com.productivity.wind.Imports.Utils.NavControl.*
import com.productivity.wind.Screens.*
import com.productivity.wind.Imports.Utils.String.*
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material.icons.filled.*
import com.productivity.wind.*
import com.productivity.wind.Imports.Utils.*
import androidx.compose.ui.unit.*
import androidx.compose.foundation.lazy.*
import com.productivity.wind.Imports.UI_visible.*

import android.content.ContentValues
import android.graphics.ImageDecoder
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import android.graphics.Bitmap

@Composable
fun SettingsScreen() {
    LazyScreen("Settings") {
        AppItem.UnlockThreshold()
		LazyItem(
			icon = { BigIcon.Lock(gold) },
			title = "Block Uninstall",
			onClick = {
				if (!Permission.deviceAdmin{
					Bar.noUninstall = yes
				}){
					Bar.noUninstall = no
					Vlog("Need Permission")
				}
			},
			endUI = {
				Text(if (Bar.noUninstall) "ON".gold() else "OFF".darkGray())
			},
			topPadding = 1.dp,
		)

		/*
		‼️‼️SAVE AND RESTORE DONT WORKKKK
        var restore = r(no)
        LazyItem(
            icon = { BigIcon.Restore(darkBlue) },
            title = "Restore",
            onClick = { 
                restore.it = yes
            },
            bottomPadding = 2.dp
        )
	    Restore(restore)
		

        var backup = r(no)
        LazyItem(
            topPadding = 1.dp,
            icon = { BigIcon.Backup(darkBlue) },
            title = "Backup",
			endUI = {
				Ctext(
					if (Bar.encryptedBackup) "encrypt".darkGray()
					else "txt".darkGray()
				) {
					Bar.encryptedBackup = !Bar.encryptedBackup
				}
			},
            onClick = { 
                backup.it = yes
            },
        )
        Backup(backup)
		*/


    

        LazyItem(
                icon = { BigIcon.Extension(0xFF9C27B0) },
                title = "Extension",
                onClick = {
                    goTo("ExtensionsScreen")
                }
        ) 
		LazyItem(
                icon = { BigIcon.Extension(0xFF9C27B0) },
                title = "Test Screen",
                onClick = {
                    goTo("TestScreen")
                }
        ) 
		LazyItem(
            icon = { BigIcon.Lock(gold) },
            title = "Grayscale",
            onClick = {
                goTo("GrayScaleScreen")
            }
        ) 
		

		
        LazyItem(
                icon = { BigIcon.VisibilityOff(0xFF03A9F4) },
                title = "Privacy",
                onClick = {
                    goTo("PrivacyScreen")
                }
        ) 
        LazyItem(
                icon = { BigIcon.Tune(0xFFB0BEC5) },
                title = "Other",
                onClick = { goTo("SettingsOtherScreen") }
        ) 
	
    }
}

@Composable()
fun PrivacyScreen() = LazyScreen("Privacy") {
   RuleCard("If") {
      var check = mState(Bar.privacyLocation)
	  var show = mState(no)
	  

	  PickLocation(show)
	  
      CheckRow("Activate at ", check) {
         Ctext("${Bar.privacyGeo.size} locations") {
			check.it = yes
			location {
				show.it = yes
				Bar.privacyLocation = yes
		    }
		 }
      } 



	  
   }
}


@Composable
fun ExtensionsScreen() = LazyScreen("Test Data") {

        LazyColumn(
			modifier = Mod.h(400)
			)
			{
            items(
                items = Bar.items.it,
                key = { it.id }
            ) { item ->

                LazzyColumn {
                    Text("Item ${item.id}")

                    LazzyRow {
                        Text("item.enumThing: ${item.enumThing}")

                        Btn("Change") {
                            if (item.enumThing == WebAction.Allow) item.enumThing = WebAction.Block else item.enumThing = WebAction.Allow    
                        }
                    }
                }

				
            }
        }

        LazzyRow {
            Btn("Add") {
                Bar.items += TestData()
            }

			Btn("Clear") {
				Bar.items.clear()
			}

            Btn("Add 10") {
                repeat(10) {
                    Bar.items += TestData()
                }
            }
        }
		
    
}



@Composable
fun GrayScaleScreen() = LazyScreen("GrayScale") {
	EmptyBox(
		text = "GrayScale",
		icon = Icons.Default.Palette,
		color = gold,
	)
	
	LazySlider(
		min = 0f,
		max = 1f,
		linear = yes,
		value = mState(0f),
	){
		DeviceGray(it)
	}

	
}
        

@Composable
fun SettingsOtherScreen() = LazyScreen("Settings") {
        LazyItem(
            icon = { BigIcon.ListAlt(0xFF90A4AE) },
            title = "Logs",
            onClick = { goTo("LogsScreen") }
        )
		LazyItem(
            icon = { Icon.Whatshot() },
            title = "Burn 5 points",
            onClick = {
				Bar.funTime -= 5
				Bar.funTime.vlog("Points left")
			}
        )
		LazyItem(
            icon = { Icon.Whatshot() },
            title = "Delete logs",
            onClick = {
				Vlog("Logs are cleared!")
				Bar.logs.clear()
			}
        )
		
		var showDeleteSure = r(no)
		IsSure(showDeleteSure) {
            AppData.deleteAll()
			CloseMyApp()
		}
		LazyItem(
            icon = { Icon.Whatshot() },
            title = "‼️ DELETE ALL DATA",
            onClick = {
				showDeleteSure.it = yes
			}
        )

		PhotoToPdfCard() 
}







@Composable
fun PhotoToPdfCard() {
    val context = LocalContext.current
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri = uri
    }

    Card(
        modifier = Mod.maxW()
    ) {
        Column(
            modifier = Mod.space(16),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Photo to PDF")

            Button(
                onClick = { picker.launch("image/*") }
            ) {
                Text("Upload photo")
            }

            imageUri?.let { uri ->
                Text("Photo selected")

                Button(
                    onClick = {
                        var pdf: PdfDocument? = null
                        var bitmap: Bitmap? = null

                        try {
                            bitmap = if (Build.VERSION.SDK_INT >= 28) {
                                ImageDecoder.decodeBitmap(
                                    ImageDecoder.createSource(
                                        context.contentResolver,
                                        uri
                                    )
                                ) { decoder, _, _ ->
                                    decoder.allocator =
                                        ImageDecoder.ALLOCATOR_SOFTWARE
                                }
                            } else {
                                @Suppress("DEPRECATION")
                                MediaStore.Images.Media.getBitmap(
                                    context.contentResolver,
                                    uri
                                )
                            }

                            pdf = PdfDocument()

                            val pageInfo = PdfDocument.PageInfo.Builder(
                                bitmap.width,
                                bitmap.height,
                                1
                            ).create()

                            val page = pdf.startPage(pageInfo)

                            page.canvas.drawBitmap(
                                bitmap,
                                0f,
                                0f,
                                null
                            )

                            pdf.finishPage(page)

                            val values = ContentValues().apply {
                                put(
                                    MediaStore.Downloads.DISPLAY_NAME,
                                    "Photo.pdf"
                                )
                                put(
                                    MediaStore.Downloads.MIME_TYPE,
                                    "application/pdf"
                                )
                                put(
                                    MediaStore.Downloads.RELATIVE_PATH,
                                    Environment.DIRECTORY_DOWNLOADS
                                )
                            }

                            val outputUri = context.contentResolver.insert(
                                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                                values
                            )

                            checkNotNull(outputUri) {
                                "Could not create PDF file"
                            }

                            context.contentResolver.openOutputStream(outputUri)
                                ?.use { stream ->
                                    pdf.writeTo(stream)
                                } ?: error("Could not open PDF output")

                            Toast.makeText(
                                context,
                                "PDF downloaded!",
                                Toast.LENGTH_SHORT
                            ).show()

                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Failed: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()

                        } finally {
                            bitmap?.recycle()
                            pdf?.close()
                        }
                    }
                ) {
                    Text("Download PDF")
                }
            }
        }
    }
}



