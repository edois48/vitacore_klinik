package vitacore.db;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class DbConfig {
    private String host="127.0.0.1", port="3306", database="vitacore_db", username="root", password="";
    private String timezone="Europe/Istanbul";
    public String getHost(){return host;} public void setHost(String v){host=v;}
    public String getPort(){return port;} public void setPort(String v){port=v;}
    public String getDatabase(){return database;} public void setDatabase(String v){database=v;}
    public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public String jdbcUrl(){return "jdbc:mysql://"+host+":"+port+"/"+database+"?useUnicode=true&characterEncoding=UTF-8&serverTimezone="+timezone+"&allowPublicKeyRetrieval=true&useSSL=false";}
    public static DbConfig load(){ DbConfig c=new DbConfig(); Properties p=new Properties(); Path f=Path.of("config","database.properties"); if(Files.exists(f)){try(InputStream in=Files.newInputStream(f)){p.load(in); c.host=p.getProperty("db.host",c.host);c.port=p.getProperty("db.port",c.port);c.database=p.getProperty("db.name",c.database);c.username=p.getProperty("db.user",c.username);c.password=p.getProperty("db.password",c.password);}catch(IOException ignored){}} return c; }
    public void save() throws IOException { Path f=Path.of("config","database.properties");Files.createDirectories(f.getParent());Properties p=new Properties();p.setProperty("db.host",host);p.setProperty("db.port",port);p.setProperty("db.name",database);p.setProperty("db.user",username);p.setProperty("db.password",password);try(OutputStream out=Files.newOutputStream(f)){p.store(out,"VitaCore Klinik JDBC ayarlari");} }
}
