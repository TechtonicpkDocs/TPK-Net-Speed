package pk.techtonic.netspeed

// Latest values sampled by SpeedService, read by DashboardFragment.
// In-memory only: the service is the single source of truth, so the
// dashboard never samples TrafficStats itself and never fights the
// service over the day baselines.
object SpeedState {
    @Volatile var down: Long = 0
    @Volatile var up: Long = 0
    @Volatile var dayTotal: Long = 0
    @Volatile var dayMobile: Long = 0
    @Volatile var dayWifi: Long = 0
    @Volatile var running: Boolean = false
}
