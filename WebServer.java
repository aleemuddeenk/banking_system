import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Supplier;

public class WebServer {
    interface Action { String run(Map<String, String> p) throws Exception; }

    static final Bank bank = new Bank();

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        bank.seed();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", ex -> send(ex, 200, "text/html; charset=utf-8", Page.HTML));
        get(server, "/api/accounts", bank::accountsJson);
        get(server, "/api/log", bank::logJson);
        get(server, "/api/rules", bank::rulesJson);

        post(server, "/api/create", p -> {
            Account a = bank.create(p.getOrDefault("type", ""), p.getOrDefault("holder", ""),
                Double.parseDouble(p.get("amount")), Integer.parseInt(p.getOrDefault("tenure", "0").isEmpty() ? "0" : p.getOrDefault("tenure", "0")));
            return String.format(Locale.US, "Opened %s account #%d for %s with Rs.%.2f", a.getType(), a.getId(), p.get("holder").trim(), a.getBalance());
        });
        post(server, "/api/deposit", p -> {
            Account a = bank.find(Integer.parseInt(p.get("id")));
            double amt = Double.parseDouble(p.get("amount"));
            a.deposit(amt);
            return String.format(Locale.US, "Deposited Rs.%.2f into #%d. New balance Rs.%.2f", amt, a.getId(), a.getBalance());
        });
        post(server, "/api/withdraw", p -> {
            Account a = bank.find(Integer.parseInt(p.get("id")));
            double amt = p.get("amount") == null || p.get("amount").isEmpty() ? 0 : Double.parseDouble(p.get("amount"));
            double paid = a.withdraw(amt);
            return String.format(Locale.US, "Withdrawal from #%d (%s): Rs.%.2f paid out. Balance now Rs.%.2f", a.getId(), a.getType(), paid, a.getBalance());
        });
        post(server, "/api/interest", p -> {
            Account a = bank.find(Integer.parseInt(p.get("id")));
            double i = a.calculateInterest();
            a.creditInterest();
            return String.format(Locale.US, "Interest Rs.%.2f credited to #%d. New balance Rs.%.2f", i, a.getId(), a.getBalance());
        });
        post(server, "/api/advance", p -> {
            Account a = bank.find(Integer.parseInt(p.get("id")));
            if (!(a instanceof FixedDeposit fd)) throw new UnsupportedOperationException("Only a Fixed Deposit can be advanced in time");
            int months = Integer.parseInt(p.getOrDefault("months", "1"));
            fd.advance(months);
            return "FD #" + a.getId() + " advanced by " + months + " month(s). Status: " + fd.status();
        });

        server.start();
        System.out.println("Bank Account Manager running at http://localhost:" + port);
    }

    static void get(HttpServer s, String path, Supplier<String> body) {
        s.createContext(path, ex -> send(ex, 200, "application/json; charset=utf-8", body.get()));
    }

    static void post(HttpServer s, String path, Action action) {
        s.createContext(path, ex -> {
            String json;
            try {
                Map<String, String> params = parse(ex);
                String msg = action.run(params);
                bank.log("OK        " + msg);
                json = "{\"ok\":true,\"message\":\"" + Json.esc(msg) + "\"}";
            } catch (NumberFormatException | NullPointerException e) {
                String msg = "Please enter valid values";
                bank.log("REJECTED  " + msg);
                json = "{\"ok\":false,\"message\":\"" + msg + "\"}";
            } catch (Exception e) {
                bank.log("REJECTED  " + e.getMessage());
                json = "{\"ok\":false,\"message\":\"" + Json.esc(e.getMessage()) + "\"}";
            }
            send(ex, 200, "application/json; charset=utf-8", json);
        });
    }

    static Map<String, String> parse(HttpExchange ex) throws IOException {
        String raw = ex.getRequestURI().getRawQuery();
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String all = (raw == null ? "" : raw) + "&" + body;
        Map<String, String> map = new HashMap<>();
        for (String pair : all.split("&")) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split("=", 2);
            map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return map;
    }

    static void send(HttpExchange ex, int code, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }
}
