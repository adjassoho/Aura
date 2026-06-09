package com.example.utils

import com.example.data.ScannedContact
import com.example.data.UserProfile

object VCardUtils {
    fun generateVCard(profile: UserProfile): String {
        val buildStr = StringBuilder()
        buildStr.append("BEGIN:VCARD\n")
        buildStr.append("VERSION:3.0\n")
        buildStr.append("FN:${profile.name}\n")
        if (profile.mtnNumber.isNotBlank()) {
            buildStr.append("TEL;TYPE=CELL;NOTE=MTN:${profile.mtnNumber}\n")
        }
        if (profile.moovNumber.isNotBlank()) {
            buildStr.append("TEL;TYPE=WORK;NOTE=Moov:${profile.moovNumber}\n")
        }
        if (profile.celtiisNumber.isNotBlank()) {
            buildStr.append("TEL;TYPE=CELL;NOTE=Celtiis:${profile.celtiisNumber}\n")
        }
        if (profile.whatsapp.isNotBlank()) {
            buildStr.append("TEL;TYPE=CELL,WhatsApp:${profile.whatsapp}\n")
        }
        buildStr.append("END:VCARD")
        return buildStr.toString()
    }

    fun parseVCard(vcardString: String): ScannedContact? {
        if (!vcardString.contains("BEGIN:VCARD")) return null
        
        var name = ""
        var mtn = ""
        var moov = ""
        var celtiis = ""
        var whatsapp = ""

        val lines = vcardString.split("\n")
        for (line in lines) {
            val cleanLine = line.trim()
            if (cleanLine.startsWith("FN:")) {
                name = cleanLine.substringAfter("FN:")
            } else if (cleanLine.startsWith("TEL;")) {
                val number = cleanLine.substringAfter(":")
                val lowerLine = cleanLine.lowercase()
                if (lowerLine.contains("mtn")) mtn = number
                else if (lowerLine.contains("moov")) moov = number
                else if (lowerLine.contains("celtiis")) celtiis = number
                else if (lowerLine.contains("whatsapp")) whatsapp = number
                else {
                    // Fallback
                    if (mtn.isEmpty()) mtn = number
                }
            }
        }
        
        if (name.isEmpty()) return null
        
        return ScannedContact(
            name = name,
            title = "AURA Contact", 
            mtnNumber = mtn,
            moovNumber = moov,
            celtiisNumber = celtiis,
            whatsapp = whatsapp
        )
    }
}
