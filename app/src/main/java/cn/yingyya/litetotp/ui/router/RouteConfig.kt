package cn.yingyya.litetotp.ui.router

enum class RouteConfig(val routeKey: String, val title: String) {
    Home("Home", "LiteTOTP"),
    Camera("Camera", "扫码添加"),
    About("About", "关于");

    companion object {
        fun fromRoute(route: String?): RouteConfig? =
            RouteConfig.entries.firstOrNull { it.routeKey == route }
    }
}