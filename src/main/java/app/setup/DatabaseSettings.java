package app.setup;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.io.*;
import java.util.Properties;
public final class DatabaseSettings {
 private DatabaseSettings(){}
 public static Path path(){return Path.of(System.getProperty("tracker.config.file",
  Path.of(System.getProperty("user.home"),".config","job-tracker","database.properties").toString()));}
 public static Properties load() throws IOException {
  Properties p=new Properties();
  if(Files.exists(path())) try(InputStream in=Files.newInputStream(path())){p.load(in);}
  return p;
 }
 public static void save(String url,String user,String password) throws IOException {
  Path file=path().toAbsolutePath(), dir=file.getParent();
  boolean existed=Files.exists(dir);
  Files.createDirectories(dir);
  if(!existed && Files.getFileStore(dir).supportsFileAttributeView("posix"))
   Files.setPosixFilePermissions(dir,PosixFilePermissions.fromString("rwx------"));
  Path tmp=Files.createTempFile(dir,"database-",".tmp");
  try{
   if(Files.getFileStore(dir).supportsFileAttributeView("posix"))
    Files.setPosixFilePermissions(tmp,PosixFilePermissions.fromString("rw-------"));
   Properties p=new Properties();p.setProperty("url",url);p.setProperty("username",user);p.setProperty("password",password);
   try(OutputStream out=Files.newOutputStream(tmp)){p.store(out,"Job Tracker database connection");}
   Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
  } finally {Files.deleteIfExists(tmp);}
 }
 public static void test(String url,String user,String password) throws Exception {
  if(!url.matches("jdbc:postgresql://[a-zA-Z0-9._-]+(:[0-9]{1,5})?/[a-zA-Z0-9_-]+"))
   throw new IllegalArgumentException("Use a PostgreSQL JDBC URL such as jdbc:postgresql://192.168.2.100:2412/jobtracker.");
  Properties p=new Properties();p.setProperty("user",user);p.setProperty("password",password);
  p.setProperty("connectTimeout","5");p.setProperty("socketTimeout","8");
  try(var c=java.sql.DriverManager.getConnection(url,p);
      var s=c.createStatement()){
   s.executeQuery("SELECT id, application_date, job_title, company_name, job_type, location, job_posting_url, application_method, status, notes, created_at, updated_at FROM job_application WHERE 1=0").close();
  }
 }
}
