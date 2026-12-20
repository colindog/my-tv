package com.colindog.mytv

/**
 * 内置公开直播源（兜底用）
 *
 * 选择顺序：
 * 1. 港澳台 -> 凤凰自有接口（保持不变，见 Request.fetchFAuth）
 * 2. 地方卫视 -> 这里配置的公开源优先，失败再回退央视频官方接口
 * 3. 央视/国际 -> 央视频官方接口优先，取流失败时用这里的源兜底
 *
 * 维护说明：
 * - 每个频道的 listOf 越靠前优先级越高，建议保留 1-3 个源。
 * - 只有配置了源的频道，才会在 mustToken 被屏蔽时依然显示（见 TVList.setup）。
 * - 源地址会失效，失效后直接替换对应行即可，不需要改其它代码。
 *
 * 检测记录（2026-12-20）：
 * - CCTV1-CCTV15 使用同一套 txiptv 转发服务，playlist 与首个 ts 分片均返回 200，
 *   分片为真实 TS 数据；CCTV3/CCTV6/CCTV8 原本因 mustToken 被隐藏，配置后自动显示。
 * - 其余地址为各频道独立探测通过的源。
 */
object ChannelSources {

    // txiptv 转发服务，%04d 为频道号
    private const val TXIPTV = "http://124.165.251.82:85/tsfile/live/%s_1.m3u8?key=txiptv&playlive=1&authid=0"

    private val map: Map<String, List<String>> = mapOf(
        // ===== 央视（官方取流失败时兜底；CCTV3/6/8 依赖此源才会显示）=====
        "CCTV1 综合" to listOf(TXIPTV.format("0001")),
        "CCTV2 财经" to listOf(TXIPTV.format("0002")),
        "CCTV3 综艺" to listOf(TXIPTV.format("0003")),
        "CCTV4 中文国际" to listOf(TXIPTV.format("0004")),
        "CCTV5 体育" to listOf(TXIPTV.format("0005")),
        "CCTV6 电影" to listOf(TXIPTV.format("0006")),
        "CCTV7 国防军事" to listOf(TXIPTV.format("0007")),
        "CCTV8 电视剧" to listOf(TXIPTV.format("0008")),
        "CCTV9 纪录" to listOf(TXIPTV.format("0009")),
        "CCTV10 科教" to listOf(TXIPTV.format("0010")),
        "CCTV11 戏曲" to listOf(TXIPTV.format("0011")),
        "CCTV12 社会与法" to listOf(TXIPTV.format("0012")),
        "CCTV13 新闻" to listOf(TXIPTV.format("0013")),
        "CCTV14 少儿" to listOf(TXIPTV.format("0014")),
        "CCTV15 音乐" to listOf(TXIPTV.format("0015")),

        // ===== 地方卫视 =====
        // 东方卫视（百视通 bestv 官方 CDN）
        "东方卫视" to listOf(
            "https://bp-resource-dfl.bestv.cn/148/3/video.m3u8",
            "http://bp-resource-dfl.bestv.cn/155/3/video.m3u8"
        ),
        // 浙江卫视（浙江广电 cztv 官方 CDN）
        "浙江卫视" to listOf(
            "https://ali-m-l.cztv.com/channels/lantian/channel001/1080p.m3u8"
        ),
        // 东南卫视（福州广电 zohi 官方 CDN）
        "东南卫视" to listOf(
            "http://live.zohi.tv/video/s10001-fztv-3/index.m3u8"
        ),
        // 以下为公共转发源，可用性会波动，失效后请替换
        "江西卫视" to listOf(
            "https://live.264788.xyz/channel/jiangxiweishi?streamid=555198f31caa33506ac6abb70d788959&livekey=01WgOR41rriMmMkzNsd0U"
        ),
        "贵州卫视" to listOf(
            "https://live.264788.xyz/channel/guizhouweishi?streamid=091bd59ea031989839c23459bb8cc9d4&livekey=01WgOR41rriMmMkzNsd0U"
        ),
        "四川卫视" to listOf(
            "https://live.264788.xyz/channel/sichuanweishi4k?streamid=401bf692a1a8b91298f26077d53316d6&livekey=01WgOR41rriMmMkzNsd0U"
        ),
        "新疆卫视" to listOf(
            "https://live.264788.xyz/channel/xinjiangweishi?streamid=4f481f56ae39ce5d24203471de9df635&livekey=01WgOR41rriMmMkzNsd0U"
        )
    )

    fun of(title: String): List<String> = map[title] ?: emptyList()
}
