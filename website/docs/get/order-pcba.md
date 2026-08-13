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

The screenshots below are the exact specs we used on JLCPCB's ordering page for each board: match these when placing your own order.

## Sensing & Feedback Stickies

Order the Sensing Sticky and Feedback Sticky PCBs with the specs below.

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