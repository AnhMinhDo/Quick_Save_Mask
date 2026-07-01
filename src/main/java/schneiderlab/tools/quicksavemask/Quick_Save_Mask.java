package schneiderlab.tools.quicksavemask;

import ij.IJ;
import ij.ImagePlus;
import ij.gui.*;
import ij.io.FileSaver;
import ij.io.OpenDialog;
import ij.io.Opener;
import ij.plugin.frame.RoiManager;
import ij.plugin.tool.PlugInTool;
import ij.process.ByteProcessor;

import javax.tools.Tool;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Quick_Save_Mask extends PlugInTool {
//    private File inputDir= new File(OpenDialog.getDefaultDirectory());
    private File outputDir= new File(OpenDialog.getDefaultDirectory());
    private String outputSuffix = "_groundTruth";
    private String roiFileSuffix = "_roi";
    private boolean saveRoi = true;
    private RoiManager roiManager;

    public Quick_Save_Mask() {
        GenericDialog genericDialog = new GenericDialog("Quick_Save_Mask");
//        genericDialog.addDirectoryField("Input Folder", this.inputDir.getAbsolutePath());
        genericDialog.addDirectoryField("Output Folder", this.outputDir.getAbsolutePath());
        genericDialog.addStringField("Output Suffix", this.outputSuffix);
        genericDialog.addCheckbox("save ROI as zip file", saveRoi);
        genericDialog.showDialog();

        if (genericDialog.wasCanceled()) return;
        if (genericDialog.wasOKed()){
//            this.inputDir = new File(genericDialog.getNextString());
            this.outputDir = new File(genericDialog.getNextString());
            this.outputSuffix = genericDialog.getNextString();
            this.saveRoi = genericDialog.getNextBoolean();
        }
        this.roiManager = RoiManager.getInstance();
        if (this.roiManager == null) {
            this.roiManager = new RoiManager();
        }
//        this.roiManager.runCommand("Show All");
        this.roiManager.setVisible(true);
        Panel buttonPanel = (Panel)this.roiManager.getComponent(1);
        Checkbox showAllCheckbox = (Checkbox) buttonPanel.getComponent(9);// get the "show all" checkbox
        showAllCheckbox.setState(true);
    }

    @Override
    public void mouseClicked(ImagePlus im, MouseEvent e) {
        RoiManager roiManager = RoiManager.getInstance();
        roiManager.deselect();
        roiManager.runCommand("Combine");
        Roi roi = im.getRoi();
        if(roi == null) {
            IJ.error("There is no selection");
            return;
        }
        int w = im.getWidth();
        int h = im.getHeight();
        ByteProcessor bp = new ByteProcessor(w, h);
        bp.setValue(255);
        bp.fill(roi);
        ImagePlus groundTruth = new ImagePlus(im.getTitle()+this.outputSuffix, bp);
        String filepathString = im.getOriginalFileInfo().getFilePath();
        File file = new File(filepathString);
        String basename = getBaseName(file);
        String maskName = basename + this.outputSuffix + ".tif";
        FileSaver fileSaver = new FileSaver(groundTruth);
        File fileGroundTruth = new File(this.outputDir , maskName);
        fileSaver.saveAsTiff(fileGroundTruth.getAbsolutePath());
        if(saveRoi){
            String roiFileName = basename + this.roiFileSuffix + ".zip";
            File roiZipFile = new File(this.outputDir, roiFileName);
            roiManager.save(roiZipFile.getAbsolutePath());
        }
    }

    @Override
    public String getToolName() {
        return "Quick Save Mask";
    }

    @Override
    public void showOptionsDialog(){
        GenericDialog genericDialog = new GenericDialog("Quick_Save_Mask");
//        genericDialog.addDirectoryField("Input Folder", this.inputDir.getAbsolutePath());
        genericDialog.addDirectoryField("Output Folder", this.outputDir.getAbsolutePath());
        genericDialog.addStringField("Output Suffix", this.outputSuffix);
        genericDialog.addCheckbox("save ROI as zip file", saveRoi);
        genericDialog.showDialog();

        if (genericDialog.wasCanceled()) return;
        if (genericDialog.wasOKed()){
//            this.inputDir = new File(genericDialog.getNextString());
            this.outputDir = new File(genericDialog.getNextString());
            this.outputSuffix = genericDialog.getNextString();
            this.saveRoi = genericDialog.getNextBoolean();
        }
    }

    @Override
    public String getToolIcon() {
        return "C000R0088"; // toolbar icon (customizable)
    }

    private List<File> getTifFileList(File directory){
        List<File> fileList = new ArrayList<>();
        if (directory != null && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (isTifFile(f)) {
                        fileList.add(f);
                    }
                }
            }
        }
        return fileList;
    }

    public static String getBaseName(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        return (dot == -1) ? name : name.substring(0, dot);
    }

    public static boolean isTifFile (File file){
        Opener opener = new Opener();
        return opener.getFileType(file.getAbsolutePath()) == Opener.TIFF;
    }

}
