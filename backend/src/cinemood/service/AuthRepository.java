package cinemood.service;

import cinemood.db.Database;
import cinemood.model.Account;
import java.sql.*;

public class AuthRepository {
    public long register(String name,String email,String passwordHash)throws SQLException {
        try(Connection c=Database.connect();PreparedStatement u=c.prepareStatement("INSERT INTO app_users(display_name,email,password_hash,email_verified,role) VALUES(?,?,?,TRUE,'USER')",Statement.RETURN_GENERATED_KEYS)) {
            u.setString(1,name);u.setString(2,email);u.setString(3,passwordHash);u.executeUpdate();
            try(ResultSet keys=u.getGeneratedKeys()){if(keys.next())return keys.getLong(1);}
            throw new SQLException("Account id was not generated.");
        }
    }
    public Account byEmail(String email)throws SQLException {
        try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement("SELECT user_id,display_name,email,role,password_hash,email_verified FROM app_users WHERE email=?")){
            p.setString(1,email);try(ResultSet r=p.executeQuery()){return r.next()?account(r):null;}
        }
    }
    public Account bySessionHash(String tokenHash)throws SQLException {
        try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement("SELECT u.user_id,u.display_name,u.email,u.role,u.password_hash,u.email_verified FROM app_sessions s JOIN app_users u ON u.user_id=s.user_id WHERE s.token_hash=? AND s.expires_at>CURRENT_TIMESTAMP")){
            p.setString(1,tokenHash);try(ResultSet r=p.executeQuery()){return r.next()?account(r):null;}
        }
    }
    public void createSession(long userId,String tokenHash,Timestamp expires)throws SQLException {
        try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement("INSERT INTO app_sessions(token_hash,user_id,expires_at) VALUES(?,?,?)")){p.setString(1,tokenHash);p.setLong(2,userId);p.setTimestamp(3,expires);p.executeUpdate();}
    }
    public void deleteSession(String tokenHash)throws SQLException {
        try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement("DELETE FROM app_sessions WHERE token_hash=?")){p.setString(1,tokenHash);p.executeUpdate();}
    }
    private Account account(ResultSet r)throws SQLException{return new Account(r.getLong(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getBoolean(6));}
}
