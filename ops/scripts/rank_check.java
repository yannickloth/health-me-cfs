// rank_check.java — preflight: every proxy/<rank> referenced in the pipeline skill must
// resolve on the live litellm proxy.
//
// Creation card (ops/AGENTS.md rule 7):
//   New capability (2026-11-29). Extends nothing — sibling of the pipeline's other
//   mechanical gates (honesty_lint, fragment_drift). Applies the mechanical-gate
//   philosophy to the skill itself: if a rank name disappears from the ladder,
//   the pipeline fails loudly here instead of silently at Phase 1 invocation.
//   Scope: checks explicit `proxy/<name>` references only (unambiguous API calls).
//   Bare rank words in prose ("Major tier") are NOT checked — they are not
//   invocation-time dependencies. `proxy/<rank>` placeholders never match (the
//   character class excludes `<`).
//   Verify:    java ops/scripts/rank_check.java
//              → every rank referenced in .agents/skills/*/SKILL.md AND in
//                .opencode/agents/*.md frontmatters must appear in the proxy's
//                GET /v1/models list; exit 0.
//              A copy with a bogus `proxy/no-such-rank` → exit 1, MISSING line.
//   Semantics: STRICT by default (exit 1 on any missing rank, unreachable proxy, or
//              unreadable key file — a preflight must fail loudly).
//              --warn  advisory mode: report, exit 0.
//              --file  check a different file (repeatable). Default: the integrate-topic SKILL.md.
//              --url   proxy base URL. Default: http://127.0.0.1:4000/v1 (the laptop-p16
//                      loopback instance; server-nike is the same config over Tailscale).
//              --key   key file. Default: ~/.config/opencode/keys/litellm-proxy.key.
//
// Source of truth for the rank ladder: ~/code/nixos-config/docs/ai-ranks.md +
// services/litellm-proxy.nix (rank names are abstractions — model swaps never
// invalidate a check; only rank renames or removals do).

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class RankCheck {

    static final Pattern RANK_REF = Pattern.compile("proxy/([a-z0-9][a-z0-9-]*)");
    static final Pattern JSON_ID = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");

    public static void main(String[] args) throws Exception {
        boolean warn = false;
        String url = "http://127.0.0.1:4000/v1";
        String keyFile = System.getProperty("user.home") + "/.config/opencode/keys/litellm-proxy.key";
        List<Path> files = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--warn" -> warn = true;
                case "--url" -> url = args[++i];
                case "--key" -> keyFile = args[++i];
                case "--file" -> files.add(Paths.get(args[++i]));
                default -> files.add(Paths.get(args[i]));
            }
        }
        if (files.isEmpty()) {
            files.add(Paths.get(".agents/skills/integrate-topic/SKILL.md"));
            // Live rank references live in three places — guard all by default:
            // the pipeline skills, and the agent frontmatters (model: proxy/<rank>).
            try (Stream<Path> s = Files.list(Paths.get(".agents/skills"))) {
                s.filter(Files::isDirectory)
                 .map(d -> d.resolve("SKILL.md"))
                 .filter(Files::exists)
                 .sorted().forEach(files::add);
            } catch (IOException ignored) {
                // no skills dir -> continue with agents below
            }
            try (Stream<Path> s = Files.list(Paths.get(".opencode/agents"))) {
                s.filter(p -> p.getFileName().toString().endsWith(".md")).sorted().forEach(files::add);
            } catch (IOException ignored) {
                // no agents dir -> skill file only
            }
        }

        // 1. Collect referenced ranks (sorted, deduplicated).
        TreeSet<String> referenced = new TreeSet<>();
        for (Path f : files) {
            if (!Files.exists(f)) {
                System.out.println("rank_check: missing file " + f);
                System.exit(1);
            }
            Matcher m = RANK_REF.matcher(Files.readString(f, StandardCharsets.UTF_8));
            while (m.find()) referenced.add(m.group(1));
        }
        if (referenced.isEmpty()) {
            System.out.println("rank_check: no proxy/<rank> references found — nothing to check");
            System.exit(warn ? 0 : 1);
        }

        // 2. Fetch the proxy's model list (auth: master key, same file opencode uses).
        String key;
        try {
            key = Files.readString(Path.of(keyFile), StandardCharsets.UTF_8).strip();
        } catch (IOException e) {
            System.out.println("rank_check: cannot read key file " + keyFile + " — " + e.getMessage());
            System.exit(warn ? 0 : 1);
            return;
        }
        if (key.isEmpty()) {
            System.out.println("rank_check: key file " + keyFile + " is empty");
            System.exit(warn ? 0 : 1);
            return;
        }
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url + "/models"))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + key)
                .GET().build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            System.out.println("rank_check: proxy unreachable at " + url + " — " + e.getMessage());
            System.exit(warn ? 0 : 1);
            return;
        }
        if (response.statusCode() != 200) {
            System.out.println("rank_check: proxy " + url + " answered HTTP " + response.statusCode()
                    + " — auth or service problem; refusing to pass");
            System.exit(warn ? 0 : 1);
            return;
        }

        // 3. Compare. (Lightweight id scan of the JSON body — the shape is stable:
        //    {"data":[{"id":"sergeant",...},...]}; a full parser would add a dependency
        //    no single-file launch wants.)
        TreeSet<String> served = new TreeSet<>();
        Matcher ids = JSON_ID.matcher(response.body());
        while (ids.find()) served.add(ids.group(1));

        int missing = 0;
        List<String> lines = new ArrayList<>();
        for (String rank : referenced) {
            String verdict = served.contains(rank) ? "OK" : "MISSING";
            if (!served.contains(rank)) missing++;
            lines.add(String.format("%-9s %-28s proxy/%s", "[" + verdict + "]", rank, rank));
        }
        lines.forEach(System.out::println);
        System.out.println("rank_check: " + referenced.size() + " referenced rank(s) on "
                + (files.size() == 1 ? files.get(0).toString() : files.size() + " files")
                + " — " + missing + " missing, " + (served.size()) + " served — mode "
                + (warn ? "WARN" : "STRICT"));
        if (missing > 0 && !warn) System.exit(1);
    }
}
