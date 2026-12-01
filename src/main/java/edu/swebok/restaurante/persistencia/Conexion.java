package edu.swebok.restaurante.persistencia;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public final class Conexion {
 private Conexion(){}
 private static String env(String name,String fallback){String v=System.getenv(name);return v==null||v.isBlank()?fallback:v;}
 public static Connection abrir() throws SQLException {
  String url="jdbc:mysql://"+env("DB_HOST","localhost")+":"+env("DB_PORT","3307")+"/"+env("DB_NAME","restaurante_lab")+"?connectionTimeZone=LOCAL";
  return DriverManager.getConnection(url,env("DB_USER","root"),env("DB_PASSWORD",""));
 }
}
