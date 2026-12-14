package it.unipa.ingsicsoft;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GdxTestRunner {
    private static HeadlessApplication app;

    public static void init() {
        if (app == null) {
            HeadlessApplicationConfiguration config = new HeadlessApplicationConfiguration();
            app = new HeadlessApplication(new ApplicationAdapter() {}, config);
            Gdx.gl = mock(GL20.class);
            Gdx.gl20 = Gdx.gl;
            
            // Mock file system to make assets available
            setupMockFileSystem();
        }
    }
    
    private static void setupMockFileSystem() {
        // Mock Gdx.files to return true for asset existence
        FileHandle mockFile = mock(FileHandle.class);
        when(mockFile.exists()).thenReturn(true);
        when(mockFile.isDirectory()).thenReturn(false);
        when(mockFile.list()).thenReturn(new Array<>());
        
        // Note: This is a simplified mock - in a real scenario, you'd want to 
        // copy test assets to a temporary location or use a proper test resource loader
        // For now, we're just ensuring the test doesn't crash on file not found
    }
}
