package com.colindog.mytv

/**
 * 内置公开直播源（唯一取流来源）
 *
 * 说明：
 * - 港澳台不走这里，仍由 Request.fetchFAuth 访问凤凰官方接口。
 * - 其余频道（央视/地方/国际）全部直接使用这里配置的公开源，不再依赖央视频接口。
 * - 每个频道按顺序尝试，第一个失败自动换下一个；全部失败才提示无源。
 * - 只有配置了源的频道才会显示在列表里（见 TVList.setup）。
 *
 * 维护：源失效时只改对应行即可，不需要动其它代码。
 * 全部地址于 2026-12-20 逐个实测通过（HTTP 200 + 真实 HLS/TS 内容）。
 */
object ChannelSources {

    // txiptv 转发服务，%s 为频道号（0001=CCTV1 ... 0015=CCTV15）
    private const val TXIPTV = "http://124.165.251.82:85/tsfile/live/%s_1.m3u8?key=txiptv&playlive=1&authid=0"

    private val map: Map<String, List<String>> = mapOf(

        // ===== 央视 =====
        "CCTV1 综合" to listOf(TXIPTV.format("0001"), "https://liveplay-srs.voc.com.cn/hls/tv/134_180adf.m3u8"),
        "CCTV10 科教" to listOf(TXIPTV.format("0010"), "http://38.75.136.137:98/gslb/dsdqbv/cctv10hd.m3u8?auth=test20251009"),
        "CCTV11 戏曲" to listOf(TXIPTV.format("0011"), "http://198.204.228.26/live/cctv11hd.m3u8"),
        "CCTV12 社会与法" to listOf(TXIPTV.format("0012"), "http://107.150.60.122/live/cctv12hd.m3u8"),
        "CCTV13 新闻" to listOf("http://ali-m-l.cztv.com/channels/lantian/channel21/1080p.m3u8", TXIPTV.format("0013")),
        "CCTV14 少儿" to listOf(TXIPTV.format("0014"), "http://38.75.136.137:98/gslb/dsdqbv/cctv14hd.m3u8?auth=test20251009"),
        "CCTV15 音乐" to listOf(TXIPTV.format("0015"), "http://gmxw.7766.org:808/hls/102/index.m3u8"),
        "CCTV16 奥林匹克" to listOf("http://38.75.136.137:98/gslb/dsdqbv/cctv16hd.m3u8?auth=test20251009", "http://38.75.136.137:98/gslb/dsdqpub/cctv16hd.m3u8?auth=testpub"),
        "CCTV17 农业农村" to listOf("http://74.91.26.218:82/live/cctv17hd.m3u8", "http://38.75.136.137:98/gslb/dsdqbv/cctv17hd.m3u8?auth=test20251009"),
        "CCTV2 财经" to listOf(TXIPTV.format("0002"), "http://107.150.60.122/live/cctv2hd.m3u8"),
        "CCTV3 综艺" to listOf(TXIPTV.format("0003"), "http://69.30.245.50/live/cctv3.m3u8"),
        "CCTV4 中文国际" to listOf(TXIPTV.format("0004"), "https://cdnbarinas.tvzamora.com/cctv/index.m3u8"),
        "CCTV5 体育" to listOf(TXIPTV.format("0005"), "http://120.76.248.139/live/bfgd/4200000246.m3u8"),
        "CCTV5+ 体育赛事" to listOf("http://120.76.248.139/live/bfgd/4200000246.m3u8", "http://223.78.65.165:9901/tsfile/live/0006_1.m3u8?key=txiptv&playlive=1&authid=0"),
        "CCTV6 电影" to listOf(TXIPTV.format("0006"), "http://74.91.26.218:82/live/cctv6hd.m3u8"),
        "CCTV7 国防军事" to listOf(TXIPTV.format("0007"), "http://74.91.26.218:82/live/cctv7hd.m3u8"),
        "CCTV8 电视剧" to listOf(TXIPTV.format("0008"), "http://192.151.150.154/live/cctv8k.m3u8"),
        "CCTV8K 超高清" to listOf("http://192.151.150.154/live/cctv8k.m3u8"),
        "CCTV9 纪录" to listOf(TXIPTV.format("0009"), "https://xykt-fix.github.io/Y77.m3u8"),
        "世界地理" to listOf("http://38.75.136.137:98/gslb/dsdqpub/sjdl.m3u8?auth=testpub", "http://63.141.230.178:82/gslb/zbdq5.m3u8?id=sjdl"),
        "兵器科技" to listOf("http://38.75.136.137:98/gslb/dsdqpub/gfjs.m3u8?auth=testpub", "http://63.141.230.178:82/gslb/zbdq5.m3u8?id=gfjs"),
        "央视台球" to listOf("http://38.75.136.137:98/gslb/dsdqpub/ystq.m3u8?auth=testpub", "http://107.150.60.122/live/ystq.m3u8"),
        "央视文化精品" to listOf("http://107.150.60.122/live/ysjp.m3u8", "http://38.75.136.137:98/gslb/dsdqpub/ysjp.m3u8?auth=testpub"),
        "女性时尚" to listOf("http://38.75.136.137:98/gslb/dsdqpub/nxss.m3u8?auth=testpub", "http://63.141.230.178:82/gslb/zbdq5.m3u8?id=nxss"),
        "怀旧剧场" to listOf("http://38.75.136.137:98/gslb/dsdqpub/hjjc.m3u8?auth=testpub", "http://63.141.230.178:82/gslb/zbdq5.m3u8?id=hjjc"),
        "电视指南" to listOf("http://63.141.230.178:82/gslb/zbdq5.m3u8?id=dszn"),
        "第一剧场" to listOf("http://107.150.60.122/live/dyjc.m3u8", "http://38.75.136.137:98/gslb/dsdqpub/dyjc.m3u8?auth=testpub"),
        "风云剧场" to listOf("http://38.75.136.137:98/gslb/dsdqpub/fyjc.m3u8?auth=testpub", "http://173.208.212.130:8181/720p/fyjc.m3u8"),
        "风云足球" to listOf("http://38.75.136.137:98/gslb/dsdqpub/fyzq.m3u8?auth=testpub", "http://63.141.230.178:82/gslb/zbdq5.m3u8?id=fyzq"),
        "风云音乐" to listOf("http://38.75.136.137:98/gslb/dsdqpub/fyyy.m3u8?auth=testpub", "http://63.141.230.178:82/gslb/zbdq5.m3u8?id=fyyy"),
        "高尔夫网球" to listOf("http://38.75.136.137:98/gslb/dsdqpub/gefwq.m3u8?auth=testpub", "http://104.152.209.49:8181/720p/gefwq.m3u8"),

        // ===== 地方 / 教育 =====
        "CETV1" to listOf("http://198.204.228.26/live/cetv1hd.m3u8", "http://63.141.230.178:82/gslb/zbdq5.m3u8?id=cetv1hd"),
        "东南卫视" to listOf("http://120.76.248.139/live/bfgd/4200000483.m3u8", "http://38.75.136.137:98/gslb/dsdqpub/dnwshd.m3u8?auth=testpub"),
        "东方卫视" to listOf("http://bp-resource-dfl.bestv.cn/148/3/video.m3u8", "http://bp-resource-dfl.bestv.cn/155/3/video.m3u8"),
        "兵团卫视" to listOf("http://liveout.btzx.com.cn/62ds9e/4nxdih.m3u8?fbl=", "http://124.88.144.73:1935/live/xwzh/playlist.m3u8?zxinjd"),
        "北京卫视" to listOf("http://120.76.248.139/live/bfgd/4200000083.m3u8", "http://107.150.60.122/live/bjwshd.m3u8"),
        "四川卫视" to listOf("http://38.75.136.137:98/gslb/dsdqpub/scwshd.m3u8?auth=testpub", "http://107.150.60.122/live/scwshd.m3u8"),
        "天津卫视" to listOf("http://107.150.60.122/live/tjwshd.m3u8", "http://63.141.230.178:82/gslb/zbdq5.m3u8?id=tjwshd"),
        "安徽卫视" to listOf("http://107.150.60.122/live/ahwshd.m3u8", "http://198.204.228.26/live/ahwshd.m3u8"),
        "山东卫视" to listOf("http://120.76.248.139/live/bfgd/4200000099.m3u8", "http://107.150.60.122/live/sdwshd.m3u8"),
        "广东卫视" to listOf("http://120.76.248.139/live/bfgd/4200000092.m3u8", "http://38.75.136.137:98/gslb/dsdqpub/gdwshd.m3u8?auth=testpub"),
        "广西卫视" to listOf("http://120.76.248.139/live/bfgd/4200000116.m3u8", "http://198.204.228.26/live/gxwshd.m3u8"),
        "新疆卫视" to listOf("http://38.75.136.137:98/gslb/dsdqpub/xjws.m3u8?auth=testpub", "http://198.204.228.26/live/xjws.m3u8"),
        "江苏卫视" to listOf("http://107.150.60.122/live/jswshd.m3u8", "http://38.75.136.137:98/gslb/dsdqbv/jswshd.m3u8?auth=test20251009"),
        "江西卫视" to listOf("http://38.75.136.137:98/gslb/dsdqpub/jxwshd.m3u8?auth=testpub", "http://107.150.60.122/live/jxwshd.m3u8"),
        "河北卫视" to listOf("http://120.76.248.139/live/bfgd/4200000108.m3u8", "http://event.pull.hebtv.com/jishi/weishi_tingyun.m3u8"),
        "河南卫视" to listOf("http://107.150.60.122/live/hawshd.m3u8", "http://38.75.136.137:98/gslb/dsdqpub/hawshd.m3u8?auth=testpub"),
        "浙江卫视" to listOf("http://ali-m-l.cztv.com/channels/lantian/channel001/1080p.m3u8", "http://ali-m-l.cztv.com:80/channels/lantian/channel001/1080p.m3u8"),
        "海南卫视" to listOf("http://120.76.248.139/live/bfgd/4200000473.m3u8"),
        "深圳卫视" to listOf("http://120.76.248.139/live/bfgd/4200000100.m3u8", "http://38.75.136.137:98/gslb/dsdqpub/szwshd.m3u8?auth=testpub"),
        "湖北卫视" to listOf("http://120.76.248.139/live/bfgd/4200000102.m3u8", "http://107.150.60.122/live/hbwshd.m3u8"),
        "湖南卫视" to listOf("http://hlsal-ldvt.qing.mgtv.com/nn_live/nn_x64/Y2RuZXhfaWQ9YWxfaGxzX2xkdnQmZT02OTE0NjA0JnY9MSZpZD1ITldTWkdTVCZzPTcwN2RiYTc2YzJjNmJmMTQ4MmUyZGYzOWU2NWM3YWFi/HNWSZGST.m3u8", "http://hlsal-ldvt.qing.mgtv.com/nn_live/nn_x64/dWlwPTEyNy4wLjAuMSZ1aWQ9cWluZy1jbXMmbm5fdGltZXpvbmU9OCZjZG5leF9pZD1hbF9obHNfbGR2dCZ1dWlkPTliODY4NmU5ZTM2YzYwMmMmZT02OTE0NjA0JnY9MSZpZD1ITldTWkdTVCZzPTcwN2RiYTc2YzJjNmJmMTQ4MmUyZGYzOWU2NWM3YWFi/HNWSZGST.m3u8"),
        "贵州卫视" to listOf("http://38.75.136.137:98/gslb/dsdqpub/gzwshd.m3u8?auth=testpub", "http://204.12.221.218:8181/3m1080p/gzws.m3u8"),
        "辽宁卫视" to listOf("http://204.12.221.218:8181/3m1080p/lnws.m3u8", "http://198.204.228.26/live/lnwshd.m3u8"),
        "重庆卫视" to listOf("http://107.150.60.122/live/cqwshd.m3u8", "http://63.141.230.178:82/gslb/zbdq5.m3u8?id=cqwshd"),
        "黑龙江卫视" to listOf("http://120.76.248.139/live/bfgd/4200000095.m3u8", "http://38.75.136.137:98/gslb/dsdqpub/hljwshd.m3u8?auth=testpub"),

        // ===== 国际 =====
        "CGTN" to listOf("https://0472.org/hls/cgtn.m3u8", "https://0472.org/hls/cgtnx.m3u8"),
        "CGTN 俄语频道" to listOf("https://0472.org/hls/cgtne.m3u8"),
        "CGTN 法语频道" to listOf("https://0472.org/hls/cgtnf.m3u8", "http://espanol-liveali.cgtn.com/hls/LSveOGBaBw41Ea7ukkVAUdKQ220802LSTexu6xAuFH8VZNBLE1ZNEa220802cd.m3u8"),
        "CGTN 纪录频道" to listOf("https://amg00405-rakutentv-cgtndocumentary-rakuten-0ql8j.amagi.tv/master.m3u8", "https://hlspackager.akamaized.net/live/DB/CGTN_DOCUMENTARY/HLS/CGTN_DOCUMENTARY.m3u8"),
        "CGTN 西班牙语频道" to listOf("http://45.186.106.147:8880/play/a06f/index.m3u8", "https://cdnbarinas.tvzamora.com/cgtn/index.m3u8"),
    )

    fun of(title: String): List<String> = map[title] ?: emptyList()
}
