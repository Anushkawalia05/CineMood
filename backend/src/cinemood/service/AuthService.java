package cinemood.service;

import cinemood.model.Account;
import cinemood.model.AuthSession;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.regex.Pattern;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthService {
    private static final int ITERATIONS=600_000;
    private static final Pattern EMAIL=Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",Pattern.CASE_INSENSITIVE);
    private final AuthRepository repository=new AuthRepository();
    private final SecureRandom random=new SecureRandom();
    public String register(String name,String email,char[] password)throws Exception {
        String cleanName=name==null?"":name.trim(),cleanEmail=email==null?"":email.trim().toLowerCase();
        if(cleanName.length()<2||cleanName.length()>80)throw new IllegalArgumentException("Name must contain 2 to 80 characters.");
        if(!EMAIL.matcher(cleanEmail).matches()||cleanEmail.length()>254)throw new IllegalArgumentException("Enter a valid email address.");
        if(password==null||password.length<12||password.length>128)throw new IllegalArgumentException("Use a password between 12 and 128 characters.");
        byte[] salt=new byte[16];random.nextBytes(salt);String hash=hashPassword(password,salt);
        repository.register(cleanName,cleanEmail,hash);
        return cleanEmail;
    }
    public AuthSession login(String email,char[] password)throws Exception {
        Account account=repository.byEmail(email==null?"":email.trim().toLowerCase());
        if(account==null||account.passwordHash()==null||!checkPassword(password,account.passwordHash()))throw new IllegalArgumentException("Email or password is incorrect.");
        String token=randomToken();repository.createSession(account.id(),sha256(token),Timestamp.from(Instant.now().plusSeconds(1209600)));
        return new AuthSession(token,account);
    }
    public Account authenticate(String token)throws SQLException{return token==null?null:repository.bySessionHash(sha256(token));}
    public void logout(String token)throws SQLException{if(token!=null)repository.deleteSession(sha256(token));}
    private String hashPassword(char[] password,byte[] salt)throws Exception {
        PBEKeySpec spec=new PBEKeySpec(password,salt,ITERATIONS,256);byte[] hash=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();spec.clearPassword();
        return "pbkdf2-sha256$"+ITERATIONS+"$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(hash);
    }
    private boolean checkPassword(char[] password,String encoded)throws Exception {
        if(password==null)return false;String[] parts=encoded.split("\\$");if(parts.length!=4||!parts[0].equals("pbkdf2-sha256"))return false;
        PBEKeySpec spec=new PBEKeySpec(password,Base64.getDecoder().decode(parts[2]),Integer.parseInt(parts[1]),256);byte[] actual=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();spec.clearPassword();return MessageDigest.isEqual(actual,Base64.getDecoder().decode(parts[3]));
    }
    private String randomToken(){byte[] bytes=new byte[32];random.nextBytes(bytes);return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);}
    private String sha256(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
