package com.colindog.mytv

import android.util.Log
import com.colindog.mytv.Utils.getDateFormat
import com.colindog.mytv.api.ApiClient
import com.colindog.mytv.api.FAuth
import com.colindog.mytv.api.FAuthService
import com.colindog.mytv.api.FEPG
import com.colindog.mytv.models.TVViewModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * 只保留凤凰卫视（港澳台）的取流与节目单。
 * 央视频相关接口、签名、埋点逻辑已全部移除。
 */
object Request {
    private const val TAG = "Request"

    private val apiClient by lazy { ApiClient() }
    private val fAuthService: FAuthService by lazy { apiClient.fAuthService }

    // 凤凰接口的清晰度 token，为空时取 HD
    private var tokenFH = ""

    private var callFAuth: Call<FAuth>? = null

    private var listener: RequestListener? = null

    // 地址就绪回调：用于直播断流后自动续播
    var onUrlReady: ((TVViewModel) -> Unit)? = null

    fun onDestroy() {
        cancelCall()
    }

    private fun cancelCall() {
        callFAuth?.cancel()
        callFAuth = null
    }

    /**
     * 港澳台取流：向凤凰申请带时效签名的直播地址。
     */
    private fun fetchFAuth(tvModel: TVViewModel) {
        cancelCall()

        val title = tvModel.getTV().title

        var qa = "HD"
        if (tokenFH != "") {
            qa = "FHD"
        }

        callFAuth = fAuthService.getAuth(tokenFH, tvModel.getTV().pid, qa)
        callFAuth?.enqueue(object : Callback<FAuth> {
            override fun onResponse(call: Call<FAuth>, response: Response<FAuth>) {
                if (response.isSuccessful && response.body()?.data?.live_url != null) {
                    val url = response.body()?.data?.live_url!!
                    tvModel.addVideoUrl(url)
                    tvModel.allReady()
                    tvModel.tokenFHRetryTimes = 0
                    onUrlReady?.invoke(tvModel)
                } else {
                    Log.e(TAG, "$title auth status error ${response.code()}")
                    if (tvModel.tokenFHRetryTimes < tvModel.tokenFHRetryMaxTimes) {
                        tvModel.tokenFHRetryTimes++
                        fetchFAuth(tvModel)
                    }
                }
            }

            override fun onFailure(call: Call<FAuth>, t: Throwable) {
                Log.e(TAG, "$title auth request error $t")
                if (tvModel.tokenFHRetryTimes < tvModel.tokenFHRetryMaxTimes) {
                    tvModel.tokenFHRetryTimes++
                    fetchFAuth(tvModel)
                }
            }
        })
    }

    fun fetchData(tvModel: TVViewModel) {
        fetchFAuth(tvModel)
    }

    /**
     * 凤凰节目单，用于「正在播」信息。
     */
    fun fetchFEPG(tvViewModel: TVViewModel) {
        val title = tvViewModel.getTV().title
        fAuthService.getEPG(tvViewModel.getTV().pid, getDateFormat("yyyyMMdd"))
            .enqueue(object : Callback<List<FEPG>> {
                override fun onResponse(
                    call: Call<List<FEPG>>,
                    response: Response<List<FEPG>>
                ) {
                    if (response.isSuccessful) {
                        val program = response.body()
                        if (program != null) {
                            tvViewModel.addFEPG(program)
                            Log.d(TAG, "$title program ${program.size}")
                        }
                    } else {
                        Log.w(TAG, "$title program error")
                    }
                }

                override fun onFailure(call: Call<List<FEPG>>, t: Throwable) {
                    Log.e(TAG, "$title program request failed $t")
                }
            })
    }

    interface RequestListener {
        fun onRequestFinished(message: String?)
    }

    fun setRequestListener(listener: RequestListener) {
        this.listener = listener
    }
}
