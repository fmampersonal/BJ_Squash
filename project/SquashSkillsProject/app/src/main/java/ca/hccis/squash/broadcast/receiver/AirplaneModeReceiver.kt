package ca.hccis.squash.broadcast.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import ca.hccis.squash.utility.CisUtility
import ca.hccis.squash.viewmodel.SquashSkillsViewModel

/**
 * A BroadcastReceiver that listens for changes in the airplane mode state.
 * This receiver is triggered when the airplane mode is enabled or disabled on the device.
 * Author: Mike Tamatey
 * Date: 2025-01-11
 */

class AirplaneModeReceiver :BroadcastReceiver() {

    private var squashSkillsViewModel: SquashSkillsViewModel? = null
    fun setViewModel(viewModelIn: SquashSkillsViewModel){
        CisUtility.log("BJTEST","Setting the view model")
        squashSkillsViewModel = viewModelIn
    }

    // this function will be executed when the user changes his airplane mode
    override fun onReceive(context: Context?, intent: Intent?) {

        //if getBooleanExtra contains null value,it will directly return back
        val isAirplaneModeEnabled = intent?.getBooleanExtra("state", false) ?: return

        //checking whether airplane mode is enabled or not
        CisUtility.log("BJTEST","setting is in airplane mode from receiver: "+isAirplaneModeEnabled)
        if (isAirplaneModeEnabled) {
            //showing the toast message if airplane mode is enabled
            squashSkillsViewModel?.setIsInAirplaneMode(isAirplaneModeEnabled)
            Toast.makeText(context, "Airplane Mode Enabled", Toast.LENGTH_LONG).show()
        } else {
            //showing the toast message if airplane mode is disabled
            squashSkillsViewModel?.setIsInAirplaneMode(isAirplaneModeEnabled)
            Toast.makeText(context, "Airplane Mode Disabled", Toast.LENGTH_LONG).show()
        }
    }
}