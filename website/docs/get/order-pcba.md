---
sidebar_position: 3
title: Order PCBA
description: " "
---

# Order PCBA

PCBA order can be directly placed from EasyEDA, under **Export (R) > Order PCB/FPC at JLCPCB...**.

<img
  src={require('@site/static/img/figures/pcba-easyeda-order.png').default}
  alt="EasyEDA Export menu open, with Order PCB/FPC at JLCPCB highlighted"
  style={{display: 'block', width: '80%'}}
/>

:::danger[Important]
Make sure to select **PCBA**, not just PCB! The boards need their components assembled, not just fabricated bare. On [JLCPCB](https://cart.jlcpcb.com/quote)'s site, you'll first choose the **PCB** specs, then continue on to choose the **PCBA** specs before checking out.
:::

The screenshots below show example orders. For the Sensing and Feedback boards, read the project specifications and assembly notes below before copying settings from the screenshots.

## Sensing & Feedback Stickies

### Board size and copper layers

The supplied EasyEDA Pro projects contain the following individual board specifications:

| Board | Project file | Board size | Copper layers |
| --- | --- | --- | --- |
| Sensing Sticky | [sensing_sticky_pcb.epro2](https://github.com/cat-Yu/sensorimotor-stickies/blob/main/PCB/Sensing_Sticky/sensing_sticky_pcb.epro2) | 15 × 15 mm | 2 (top and bottom) |
| Feedback Sticky | [feedback_sticky_pcb.epro2](https://github.com/cat-Yu/sensorimotor-stickies/blob/main/PCB/Feedback_Sticky/feedback_sticky_pcb.epro2) | 15 × 15 mm | 2 (top and bottom) |

These values are taken from the `ProDoc_V1-SENSE_2026-08-03` and `ProDoc_V1-FEEDBACK_2026-08-03` projects: both board outlines are 590.5512 mil (15 mm) square, and their inner copper layers are disabled. Panelization is disabled in both projects.

:::warning[The order screenshots differ from the supplied projects]
The screenshots below list **4 layers** and dimensions of **71 × 71 mm** (Sensing) and **81 × 71 mm** (Feedback). Those values do not match the supplied individual board designs. A JLCPCB detection of **2 layers, 15 × 15 mm** is consistent with these projects; do not override it simply to match the screenshots. Check the exported Gerbers against the project revision you are ordering, and confirm any intended panelization separately.
:::

<div style={{display: 'flex', gap: '1rem', flexWrap: 'wrap'}}>
<img
  src={require('@site/static/img/jlc_specs/sensing-sticky-pcb.png').default}
  alt="JLCPCB PCB specs for the Sensing Sticky board"
  style={{width: '45%'}}
/>
<img
  src={require('@site/static/img/jlc_specs/feedback-sticky-pcb.png').default}
  alt="JLCPCB PCB specs for the Feedback Sticky board"
  style={{width: '45%'}}
/>
</div>

Both boards use the same PCBA assembly specs:

<img
  src={require('@site/static/img/jlc_specs/sticky-pcba-spec.png').default}
  alt="JLCPCB PCBA assembly specs shared by the Sensing Sticky and Feedback Sticky boards"
  style={{display: 'block', width: '80%'}}
/>

### U2 and H4 missing from the BOM

JLCPCB may report designators that appear in the PCB or placement file but are absent from the bill of materials (BOM). The supplied projects explicitly set **Add into BOM = no** for these connectors:

| Designator | Board | Purpose | How to use it without an assembled header |
| --- | --- | --- | --- |
| U2 | Sensing and Feedback | Four-pin SWD programming connection, 2.54 mm pitch | Contact the pads with a pogo-pin probe clip connected to a J-Link programmer. See [Firmware Setup & Flashing](/docs/use/firmware-setup). |
| H4 | Feedback only | Four-pin motor-output connector, 1.27 mm pitch | Solder the motor wires directly to the pads. One motor connects across AOUT1–AOUT2; an optional second motor connects across BOUT1–BOUT2. |

For this assembly approach, leave **U2 and H4 unassembled** and retain their footprints on the PCB. Reconcile any BOM/placement-file warning by identifying these references as not to be assembled; do not select arbitrary replacement parts just to clear the warning. If headers are desired instead, include the correct connector parts in the BOM and confirm assembly support with the manufacturer.

H4 is a connector footprint, not a vibration motor. Purchase the motors separately and attach them after assembly; the [PCB & Electronics guide](/docs/get/pcb-electronics) identifies the motor used in the project. Likewise, a pogo-pin clip provides temporary electrical contact only: a compatible programmer is still required to flash firmware through U2.

## Tactile Sensing Patch (optional)

The tactile sensing patch is made of three flexible boards. Start with the multiplexer (mux) extension board:

<img
  src={require('@site/static/img/jlc_specs/tactile-mux-extension-pcb.png').default}
  alt="JLCPCB PCB specs for the Tactile Mux Extension flex board"
  style={{display: 'block', width: '45%'}}
/>

Then order the row patch and column patch. Note that all three tactile boards are **FPCBs (flexible PCBs)**, not rigid PCBs — select the flex board options on JLCPCB accordingly.

<div style={{display: 'flex', gap: '1rem', flexWrap: 'wrap'}}>
<img
  src={require('@site/static/img/jlc_specs/tactile-rows-patch-pcb.png').default}
  alt="JLCPCB PCB specs for the Tactile Rows Patch flex board"
  style={{width: '45%'}}
/>
<img
  src={require('@site/static/img/jlc_specs/tactile-columns-patch-pcb.png').default}
  alt="JLCPCB PCB specs for the Tactile Columns Patch flex board"
  style={{width: '45%'}}
/>
</div>

All flexible PCBs need assumbly too:

<img
  src={require('@site/static/img/jlc_specs/tactile-mux-extension-pcba-spec.png').default}
  alt="JLCPCB PCBA assembly specs for the Tactile Mux Extension flex board"
  style={{display: 'block', width: '80%'}}
/>
