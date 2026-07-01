package schneiderlab.tools.quicksavemask;

import ij.ImagePlus;
import ij.gui.ImageWindow;

import java.awt.*;
import java.io.File;
import java.util.List;

public class ImageWindowWithNextButton extends ImageWindow {
    private List<File> fileList;
    private int currentIndex;
    public ImageWindowWithNextButton(List<File> fileList) {
        super(new ImagePlus(fileList.get(0).getAbsolutePath()));
        this.fileList=fileList;
        this.currentIndex=0;
        Button nextButton = new Button("Next");
        Button previousButton = new Button("Previous");
        this.add(previousButton);
        this.add(nextButton);
        this.pack();
    }

}
