package com.search;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
public class FileScanner {
   private static final Pattern TOKEN_PATTERN = Pattern.compile("[a-z0-9]+");
   private static final Set<String> DEFAULT_EXTENSIONS = Set.of(".txt",".log",".md",".java",".c",".cpp",".h",".py");
  
   public record TokenHit(String word, String filePath, int lineNumber){}

   public List<TokenHit> scanDirectory(Path rootDir) throws IOException {
     if(!Files.exists(rootDir)|| !Files.isDirectory(rootDir)){
        throw new IOException("Invalid directory: " + rootDir);
     }
     List<TokenHit> hits = new ArrayList<>();
     try(Stream<Path> walk = Files.walk(rootDir)){
        List<Path> files = walk.filter(Files::isRegularFile)//filters regular files and matching extensions
                 .filter(this::hasAllowedExtension)    
                 .toList();
        for(Path file : files){
            scanSingleFile(file,hits);
        }
     }
     return hits;
   }
   private boolean hasAllowedExtension(Path path){
    String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
    for(String ext : DEFAULT_EXTENSIONS){
        if(name.endsWith(ext)){
            return true;
        }
    }
    return false;
   }
   private void scanSingleFile(Path file, List<TokenHit> hits){
     try(BufferedReader reader = Files.newBufferedReader(file,StandardCharsets.UTF_8)){
        String line;
        int lineNo = 0;
        while((line = reader.readLine()) != null){
            lineNo++;
            Matcher matcher = TOKEN_PATTERN.matcher(line.toLowerCase(Locale.ROOT));//lowercases each line
            while(matcher.find()){
                hits.add(new TokenHit(matcher.group(), file.toString(),lineNo));
            }
        }
     } catch(IOException e){
        System.err.printf("Warning : Skipping unreadable file '%s' (%s)%n",file,e.getMessage());
     }
   }
}
