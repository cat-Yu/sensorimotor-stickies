---
sidebar_position: 1
title: PCB & Electronics
description: " "
---

# PCB & Electronics

<img
  src={require('@site/static/img/figures/pcb-annotated.png').default}
  alt="Annotated sensing (left, yellow) and feedback (right, blue) PCBs, labeling the expansion port, IMU, battery connector, power switch, LED, motor connectors, SWD interface, reset buttons, and antenna"
  style={{float: 'right', width: '45%', marginLeft: '1.5rem', marginBottom: '1rem'}}
/>

Both sensing and feedback stickies are built around the nRF52832. 

The sensing Sticky integrates a 6-axis IMU and an expansion port for optional add-on sensing. The feedback Sticky integrates a motor driver and up to 2 ERM vibrotactile motor.
The	Vybronics [VC0720B015F](https://www.digikey.com/en/products/detail/vybronics-inc/VC0720B015F/6570601) is used in our evaluation. The motors are the only components that need to be hand-soldered with PCBA orders (see [Order PCBA](/docs/get/order-pcba) for ordering details).

All schematics and layouts are available at our [GitHub Repo](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/PCB), including:
- [sensing sticky](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/PCB/Sensing_Sticky),
- [feedback sticky](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/PCB/Feedback_Sticky), and
- optional [tactile expansion](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/PCB/Sensing_Expansions).


Since the boards were designed using [EasyEDA](https://u.easyeda.com/), the easiest way to view the designs are to upload them into EasyEDA pro and export it into EDA other softwares if needed.

<img
  src={require('@site/static/img/figures/tactile-patch-connections.png').default}
  alt="Tactile patch connection layout: the Tactile Mux board connects via its FPC connector to the Sensing Sticky (insert direction shown), and the Tactile Columns and Tactile Rows patches sandwich a sheet of Velostat between them"
  style={{float: 'right', width: '40%', marginLeft: '1.5rem', marginBottom: '1rem'}}
/>

### Tactile Patch Assembly
To assemble the optional tactile sensing patch, sandwich a sheet of [velostat](https://www.digikey.com/en/products/detail/adafruit-industries-llc/5463/16637684) between the row and column tactile patches. The tactile patches already have adhesive on them: just peel the white protective sheet off.

### Tactile Patch Connections
The Tactile Mux board's FPC connector inserts into the Sensing Sticky's expansion port in the direction shown. The tactile columns and tactile rows patches sandwich the Velostat sheet between them, as described above. Two JST 08SUR connector cables are needed: one for each column/row patch. Here are options of different lengths, depending on desired applications:
- 2'': [1:1](https://mou.sr/4fUDdmz), [1:N](https://mou.sr/4xAW6kn)
- 6'': [1:1](https://mou.sr/4qffVLt), [1:N](https://mou.sr/4x3RB24)
- 12'': [1:1](https://mou.sr/4zhfsg1), [1:N](https://mou.sr/4zgav76)