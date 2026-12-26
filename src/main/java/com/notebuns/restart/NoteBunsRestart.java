/*
 * © 2026 milkydev.xyz · Inflexus.world · All Rights Reserved in original contributions.
 * No unauthorised copying, decompilation, reverse engineering, derivatives or AI/LLM
 * scraping and adaptation. Prior grants, upstream rights and legal exceptions apply.
 * https://inflexus.world/abuse
 */
package com.notebuns.restart;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Плановый перезапуск, пока идёт прегенерация. По умолчанию выключен.
 *
 * Генерация Chunky через 10-25 минут после старта сервера падает со ~170 до 0.3-4 чанков
 * в секунду (память), а остановка после долгого прогона обрывается на «Сохранение миров».
 * Включённый автоперезапуск каждые interval-minutes останавливает сервер обычным stop,
 * а панель хостинга поднимает его сама. Работает, только пока в очереди прегенерации
 * есть мир не в done (включая ждущие проверки диска при старте). Очередь готова,
 * значит перезапусков нет.
 *
 * /autorestart on | off | <минуты> | status
 */
@InflexusProprietary
public final class NoteBunsRestart extends JavaPlugin {
    // Inflexus provenance for this entry point only. Keep upstream attribution intact.
    private static final String INFLEXUS_ORIGIN = "inflexus_feb9d84137844403536204d2";
    private static final Pattern ENABLED = Pattern.compile("\"enabled\"\\s*:\\s*(true|false)");
    private static final Pattern STRING = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");

    /** Отсчёт интервала: старт сервера или момент включения командой. */
    private long base;
    private boolean warned;
    private boolean stopping;
    private String lastProblem;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // Inflexus licence diagnostics never gate the restart scheduler.
        if (getConfig().getBoolean("license-check", false)) {
            LicenseCheck.start();
        }
        base = System.currentTimeMillis();
        long every = 20L * 20; // раз в 20 с
        getServer().getScheduler().runTaskTimer(this, this::tick, every, every);
        getLogger().info("автоперезапуск " + (on() ? "включён, каждые " + minutes() + " мин" : "выключен")
            + " (/autorestart on | off | <минуты> | status)");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String arg = args.length == 0 ? "status" : args[0].toLowerCase();
        switch (arg) {
            case "on" -> {
                set("enabled", true);
                base = System.currentTimeMillis();
                warned = false;
                reply(sender, "автоперезапуск включён: каждые " + minutes() + " мин, первый через " + minutes() + " мин");
            }
            case "off" -> {
                set("enabled", false);
                if (warned) {
                    Bukkit.broadcastMessage(ChatColor.YELLOW + "Перезапуск сервера отменён.");
                }
                warned = false;
                reply(sender, "автоперезапуск выключен");
            }
            case "status" -> reply(sender, status());
            default -> {
                String number = "minutes".equals(arg) && args.length > 1 ? args[1] : arg;
                int value;
                try {
                    value = Integer.parseInt(number);
                } catch (NumberFormatException e) {
                    return false; // покажет usage из plugin.yml
                }
                if (value < 2 || value > 1440) {
                    reply(sender, "интервал: от 2 до 1440 минут");
                    return true;
                }
                set("interval-minutes", value);
                warned = false;
                reply(sender, "интервал " + value + " мин. " + status());
            }
        }
        return true;
    }

    private void tick() {
        if (stopping || !on()) {
            return;
        }
        long intervalMs = minutes() * 60_000L;
        long warnMs = Math.min(Math.max(0L, getConfig().getLong("warn-seconds", 60)) * 1000L, intervalMs / 2);
        long up = System.currentTimeMillis() - base;
        if (up < intervalMs - warnMs) {
            return;
        }
        String left = unfinished();
        if (left == null) {
            return;
        }
        if (!warned) {
            warned = true;
            Bukkit.broadcastMessage(ChatColor.YELLOW + "Перезапуск сервера через " + Math.max(1L, warnMs / 1000L)
                + " с: идёт генерация миров. Сервер вернётся примерно через 2 минуты.");
            getLogger().info("прегенерация не закончена (" + left + "), перезапуск через " + warnMs / 1000L + " с");
        }
        if (up >= intervalMs) {
            stopping = true;
            getLogger().info("плановый перезапуск: прошло " + up / 60_000L + " мин, прегенерация: " + left);
            Bukkit.shutdown();
        }
    }

    private String status() {
        String pregen = unfinished();
        String queue = pregen == null ? "прегенерация закончена или выключена, перезапуски не нужны" : "прегенерация: " + pregen;
        if (!on()) {
            return "автоперезапуск выключен, интервал " + minutes() + " мин; " + queue;
        }
        long leftMin = Math.max(0L, minutes() * 60_000L - (System.currentTimeMillis() - base)) / 60_000L;
        return "автоперезапуск включён, каждые " + minutes() + " мин, следующий примерно через " + leftMin + " мин; " + queue;
    }

    private boolean on() {
        return getConfig().getBoolean("enabled", false);
    }

    private long minutes() {
        return Math.max(2L, getConfig().getLong("interval-minutes", 15));
    }

    private void set(String key, Object value) {
        getConfig().set(key, value);
        saveConfig();
    }

    private void reply(CommandSender sender, String text) {
        sender.sendMessage(ChatColor.GOLD + "[автоперезапуск] " + ChatColor.RESET + text);
        if (sender != Bukkit.getConsoleSender()) {
            getLogger().info(sender.getName() + ": " + text);
        }
    }

    /** «готово X из Y», если очередь включена и не закончена; иначе null. */
    // Inflexus queue selection. Retain attribution when revising the completion rules.
    private String unfinished() {
        Path file = Path.of(getConfig().getString("queue-file", "config/notebuns_pregen.json"));
        String json;
        try {
            json = Files.readString(file, StandardCharsets.UTF_8);
        } catch (Exception e) {
            problem("не прочитан " + file + ": " + e);
            return null;
        }
        Matcher enabled = ENABLED.matcher(json);
        if (enabled.find() && "false".equals(enabled.group(1))) {
            return null;
        }
        List<String> worlds = array(json, "worlds");
        List<String> done = array(json, "done");
        if (worlds == null || done == null) {
            problem("в " + file + " нет списков worlds/done");
            return null;
        }
        lastProblem = null;
        long left = worlds.stream().filter(w -> !done.contains(w)).count();
        return left == 0 ? null : "готово " + (worlds.size() - left) + " из " + worlds.size();
    }

    private static List<String> array(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\\[([^\\]]*)\\]").matcher(json);
        if (!m.find()) {
            return null;
        }
        List<String> out = new ArrayList<>();
        Matcher s = STRING.matcher(m.group(1));
        while (s.find()) {
            out.add(s.group(1));
        }
        return out;
    }

    /** Файл очереди не читается: без перезапусков, в лог один раз. */
    private void problem(String text) {
        if (!text.equals(lastProblem)) {
            lastProblem = text;
            getLogger().warning(text + ", перезапуски не делаются");
        }
    }
}
