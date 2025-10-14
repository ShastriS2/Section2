import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Scanner;

public class FormatPreservingHasher {

    // === Static secret key (change this to your own random string) ===
    private static final String SECRET_KEY = "S3cr3tKeyForBankHashing2025!"; 

    /**
     * Compute HMAC-SHA256 of input using static secret key.
     */
    private static byte[] hmacSha256(byte[] input) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(keySpec);
        return mac.doFinal(input);
    }

    /**
     * Convert digest bytes to numeric string (same length as account number).
     */
    private static String digestToDigits(byte[] digest, int length) {
        BigInteger big = new BigInteger(1, digest); // unsigned
        BigInteger modBase = BigInteger.TEN.pow(length);
        BigInteger reduced = big.mod(modBase);
        String result = reduced.toString();
        // Pad with zeros if needed
        while (result.length() < length) {
            result = "0" + result;
        }
        return result;
    }

    /**
     * Format-preserving hash for numeric account numbers.
     */
    public static String formatPreservingHash(String accountNumber) throws Exception {
        if (accountNumber == null || !accountNumber.matches("\\d+")) {
            throw new IllegalArgumentException("Account number must contain digits only.");
        }
        byte[] inputBytes = accountNumber.getBytes(StandardCharsets.UTF_8);
        byte[] digest = hmacSha256(inputBytes);
        return digestToDigits(digest, accountNumber.length());
    }

    /**
     * Main method: prompts for account number, prints hashed output.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8.name());
        try {
            System.out.print("Enter bank account number (digits only): ");
            String acct = (args.length > 0) ? args[0] : scanner.nextLine().trim();

            String fph = formatPreservingHash(acct);
            System.out.println("\nFormat-preserving hashed account number:");
            System.out.println(fph);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}
