---
sidebar_position: 2
title: Using the App
---

# Using the App

This guide walks through connecting Stickies to the companion app, running a preconfigured task, and building your own task from scratch.

## Getting Started

1. Locate the Stickies (yellow for sensing; blue for feedback) and connect them to the batteries (3.7 V, 70 mAh) through the connector.
2. Stack one battery and one Sticky and fit them into a single sleeve according to the color code (yellow for sensing; blue for feedback).

## Connect to the App

3. Open the Sensorimotor Stickies Android app.
4. Select a task, or create a new one. (Example: *Elbow Flexion Target*.)
5. Select **Start Session**.
6. Turn on the Stickies — the LED should flash blue.
7. Find each Sticky's name on the Device Setup page: `SENSE` for sensing stickies, `FB` for feedback stickies.
8. Select **Assign** and assign each Sticky on the target limb to a body position from the dropdown menu.
9. Once every Sticky is assigned, select **Continue to Calibration**.

### Calibration (example: Elbow Flexion Target)

10. Select **Begin Calibration**.
11. Read the on-screen instructions carefully and select **Start**.
12. Hold the arm straight down for 3 seconds.
13. Perform 3 arm bends during the "Capturing Motion" window — palms facing backwards, then towards the body, then forward — each within the 10-second countdown.
14. Hang the arm naturally down and hold for 3 seconds.
15. Select a policy — for this task, use the **Default** policy.
16. Set the **target value** (your bending angle) and **target tolerance** (the acceptable margin of error) based on your needs.
17. Customize the vibration pattern on the feedback Sticky from the dropdown in the **Rule Targets** menu.
18. Select **Start Session**, then **Start**, to begin the task. You should feel vibration feedback when bending the arm to the target angle you set.

## Create a Customized Task

1. Select the **+** icon in the top-right corner of the Tasks menu.
2. Enter a task name and description.
3. Select **Add Metric** to add a measurement type:
   - **Joint Angle** — the angle between two body segments.
   - **Segment Tracking** — orientation, angular velocity, and linear acceleration of a single segment.
   - **Tactile Pressure** — pressure and its distribution from a tactile patch.
4. Select the target body placement, then select **Add This Metric**.
5. Review the "Required Sensors" for your selection, and prepare the sensing Stickies you'll need before the next step.
6. Enter a calibration instruction.
7. Select a hold duration for the calibration setup.
8. Save, then create a feedback policy.
9. Select **Create Policy**.
10. Enter a policy name and description.
11. Under the Target menu, define the range, default value, and tolerance for the metric.
12. **Advanced — Custom States**: define custom metric conditions, combining sensing states with AND/OR.
13. **Advanced — Custom Feedback Patterns**: beyond the defaults (single tap, double tap, etc.), define custom vibration duration and count.
14. Add rules — select the condition that should trigger feedback.
15. Save the feedback policy. The task is now ready to use.
