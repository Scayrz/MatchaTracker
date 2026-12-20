package com.schatzi.matchatracker;

import org.junit.Test;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class IconGeneratorTest {

    @Test
    public void copyPlayStoreIcon() throws Exception {
        File projectRoot = new File(System.getProperty("user.dir")).getParentFile().getParentFile();
        File sourceFile = new File(projectRoot, "app/src/main/ic_launcher-playstore.png");
        File destFile = new File(projectRoot, "docs/icon.png");
        if (sourceFile.exists()) {
            destFile.getParentFile().mkdirs();
            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Successfully copied ic_launcher-playstore.png to docs/icon.png");
        } else {
            throw new IllegalStateException("Source playstore icon not found at: " + sourceFile.getAbsolutePath());
        }
    }
}
