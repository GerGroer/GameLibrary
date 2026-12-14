package api;

/** Данные об одной игре из Steam: appid и название — всё, что отдаёт список библиотеки. */
public record SteamGameSummary(int steamAppId, String title) {}