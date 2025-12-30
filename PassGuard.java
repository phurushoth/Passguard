import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class PassGuard {
    private static final String FILE_NAME = "vault.enc";
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private SecretKey secretKey;
    private byte[] iv;

    public PassGuard(String var1) throws Exception {
        byte[] var2 = "12345678".getBytes();
        PBEKeySpec var3 = new PBEKeySpec(var1.toCharArray(), var2, 65536, 256);
        SecretKeyFactory var4 = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] var5 = var4.generateSecret(var3).getEncoded();
        this.secretKey = new SecretKeySpec(var5, "AES");
        this.iv = Arrays.copyOfRange(var5, 0, 16);
    }

    private Map<String, String[]> loadVault() throws Exception {
        HashMap<String, String[]> var1 = new HashMap<>();
        if (!Files.exists(Paths.get("vault.enc"), new LinkOption[0])) {
            return var1;
        } else {
            byte[] var2 = Files.readAllBytes(Paths.get("vault.enc"));
            String var3 = this.decrypt(var2);
            if (!var3.isEmpty()) {
                String[] var4 = var3.split("\n");
                for (String var8 : var4) {
                    String[] var9 = var8.split(",");
                    if (var9.length == 3) {
                        var1.put(var9[0], new String[]{var9[1], var9[2]});
                    }
                }
            }
            return var1;
        }
    }

    private void saveVault(Map<String, String[]> var1) throws Exception {
        StringBuilder var2 = new StringBuilder();
        for (Map.Entry<String, String[]> var4 : var1.entrySet()) {
            var2.append(var4.getKey()).append(",")
                .append(var4.getValue()[0]).append(",")
                .append(var4.getValue()[1]).append("\n");
        }
        byte[] var5 = this.encrypt(var2.toString());
        Files.write(Paths.get("vault.enc"), var5, new OpenOption[0]);
    }

    private byte[] encrypt(String var1) throws Exception {
        Cipher var2 = Cipher.getInstance("AES/CBC/PKCS5Padding");
        var2.init(Cipher.ENCRYPT_MODE, this.secretKey, new IvParameterSpec(this.iv));
        return var2.doFinal(var1.getBytes());
    }

    private String decrypt(byte[] var1) throws Exception {
        Cipher var2 = Cipher.getInstance("AES/CBC/PKCS5Padding");
        var2.init(Cipher.DECRYPT_MODE, this.secretKey, new IvParameterSpec(this.iv));
        return new String(var2.doFinal(var1));
    }

    public void add(String var1, String var2, String var3) throws Exception {
        Map<String, String[]> var4 = this.loadVault();
        var4.put(var1, new String[]{var2, var3});
        this.saveVault(var4);
        System.out.println("✅ Added: " + var1);
    }

    public void get(String var1) throws Exception {
        Map<String, String[]> var2 = this.loadVault();
        if (var2.containsKey(var1)) {
            String[] var3 = var2.get(var1);
            System.out.println("Service: " + var1);
            System.out.println("Username: " + var3[0]);
            System.out.println("Password: " + var3[1]);
        } else {
            System.out.println("No entry found for " + var1);
        }
    }

    public void list() throws Exception {
        Map<String, String[]> var1 = this.loadVault();
        if (var1.isEmpty()) {
            System.out.println("🔒 Vault is empty");
        } else {
            System.out.println("Services stored:");
            for (String var3 : var1.keySet()) {
                System.out.println("- " + var3);
            }
        }
    }

    public static void main(String[] var0) throws Exception {
        if (var0.length < 2) {
            System.out.println("Usage: java PassGuard <masterPassword> <command> [options]");
            System.out.println("Commands:");
            System.out.println("  add <service> <username> <password>");
            System.out.println("  get <service>");
            System.out.println("  list");
        } else {
            String var1 = var0[0];
            String var2 = var0[1];
            PassGuard var3 = new PassGuard(var1);
            switch (var2) {
                case "add":
                    if (var0.length == 5) {
                        var3.add(var0[2], var0[3], var0[4]);
                    } else {
                        System.out.println("Usage: java PassGuard <masterPassword> add <service> <username> <password>");
                    }
                    break;
                case "get":
                    if (var0.length == 3) {
                        var3.get(var0[2]);
                    } else {
                        System.out.println("Usage: java PassGuard <masterPassword> get <service>");
                    }
                    break;
                case "list":
                    var3.list();
                    break;
                default:
                    System.out.println("Unknown command: " + var2);
            }
        }
    }
}
