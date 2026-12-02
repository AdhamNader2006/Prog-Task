package Tracks;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author LENOVO
 */
import TrackObjects.TrackObject;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import java.util.ArrayList;
import java.util.List;

public class TrackView {
    private final Pane root = new Pane();
    private final List<Rectangle> checkpointShapes = new ArrayList<>();
    private final List<Rectangle> objectAreas = new ArrayList<>();

    public TrackView(Track track, double screenWidth, double screenHeight, boolean showCheckpointsDebug) {
        // 1. Outer grass background
        Rectangle outerGrass = new Rectangle(0, 0, screenWidth, screenHeight);
        outerGrass.setFill(Color.DARKGREEN);
        root.getChildren().add(outerGrass);

        // 2. Outer road shape (rounded corners like a race loop)
        Rectangle outerRoad = new Rectangle(
            track.getOuterX(),
            track.getOuterY(),
            track.getOuterWidth(),
            track.getOuterHeight()
        );
        outerRoad.setArcWidth(track.getCornerArc());
        outerRoad.setArcHeight(track.getCornerArc());
        outerRoad.setFill(Color.DIMGRAY);
        outerRoad.setStroke(Color.WHITE);
        outerRoad.setStrokeWidth(4);
        root.getChildren().add(outerRoad);

        // 3. Inner grass island (cuts out the center to form a closed loop)
        Rectangle innerGrass = new Rectangle(
            track.getInnerX(),
            track.getInnerY(),
            track.getInnerWidth(),
            track.getInnerHeight()
        );
        double innerArc = track.getInnerCornerArc();
        innerGrass.setArcWidth(innerArc);
        innerGrass.setArcHeight(innerArc);
        innerGrass.setFill(Color.GREEN);
        innerGrass.setStroke(Color.WHITE);
        innerGrass.setStrokeWidth(4);
        root.getChildren().add(innerGrass);

        // 4. Dashed lane guide along the middle of the road
        double midOffset = (track.getInnerX() - track.getOuterX()) / 2.0;
        Rectangle laneGuide = new Rectangle(
            track.getOuterX() + midOffset,
            track.getOuterY() + midOffset,
            track.getOuterWidth() - (2 * midOffset),
            track.getOuterHeight() - (2 * midOffset)
        );
        laneGuide.setArcWidth(Math.max(20, track.getCornerArc() - midOffset));
        laneGuide.setArcHeight(Math.max(20, track.getCornerArc() - midOffset));
        laneGuide.setFill(Color.TRANSPARENT);
        laneGuide.setStroke(Color.rgb(255, 255, 255, 0.55));
        laneGuide.setStrokeWidth(2);
        laneGuide.setStrokeLineCap(StrokeLineCap.ROUND);
        laneGuide.getStrokeDashArray().addAll(14.0, 14.0);
        root.getChildren().add(laneGuide);

        // 5. Start / Finish line
        Rectangle finishLine = new Rectangle(
            track.getFinishX(),
            track.getFinishY(),
            track.getFinishWidth(),
            track.getFinishHeight()
        );
        finishLine.setFill(Color.WHITE);
        finishLine.setStroke(Color.BLACK);
        finishLine.setStrokeWidth(2);
        root.getChildren().add(finishLine);

        // Checkered pattern: black boxes over the white line (one white, one black)
        double boxSize = Math.min(track.getFinishWidth(), track.getFinishHeight()) / 4.0;
        int columns = Math.max(2, (int) Math.round(track.getFinishWidth() / boxSize));
        int rows = Math.max(2, (int) Math.round(track.getFinishHeight() / boxSize));
        double boxWidth = track.getFinishWidth() / columns;
        double boxHeight = track.getFinishHeight() / rows;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if ((row + column) % 2 == 1) {
                    Rectangle box = new Rectangle(
                        track.getFinishX() + column * boxWidth,
                        track.getFinishY() + row * boxHeight,
                        boxWidth,
                        boxHeight
                    );
                    box.setFill(Color.BLACK);
                    root.getChildren().add(box);
                }
            }
        }

        // 6. Smaller checkpoints (invisible by default, cyan outline/tint in debug mode)
        for (Checkpoint cp : track.getCheckpoints()) {
            Rectangle cpRect = new Rectangle(cp.getX(), cp.getY(), cp.getWidth(), cp.getHeight());
            cpRect.setFill(showCheckpointsDebug ? Color.rgb(0, 210, 255, 0.22) : Color.TRANSPARENT);
            cpRect.setStroke(showCheckpointsDebug ? Color.CYAN : Color.TRANSPARENT);
            cpRect.setStrokeWidth(2);
            checkpointShapes.add(cpRect);
            root.getChildren().add(cpRect);
        }

        // 7. Rocks, cones, boosts and oil spills: one rectangle each, the area that
        //    Track checks when a car touches them. Invisible like the checkpoints,
        //    because the pictures are drawn by TrackObjectView. Yellow in debug mode.
        for (TrackObject object : track.getTrackObjects()) {
            Rectangle area = new Rectangle(object.getX(), object.getY(), object.getWidth(), object.getHeight());
            area.setFill(Color.TRANSPARENT);
            area.setStroke(showCheckpointsDebug ? Color.YELLOW : Color.TRANSPARENT);
            area.setStrokeWidth(2);
            objectAreas.add(area);
            root.getChildren().add(area);
        }
    }

    public Pane getRoot() {
        return root;
    }

    public void setDebugObjectAreasVisible(boolean visible) {
        for (Rectangle area : objectAreas) {
            area.setStroke(visible ? Color.YELLOW : Color.TRANSPARENT);
        }
    }

    public void setDebugCheckpointsVisible(boolean visible) {
        for (Rectangle rect : checkpointShapes) {
            rect.setFill(visible ? Color.rgb(0, 210, 255, 0.22) : Color.TRANSPARENT);
            rect.setStroke(visible ? Color.CYAN : Color.TRANSPARENT);
        }
    }
}