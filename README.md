<h1 align="center">Ping Anchor</h1>
<p align="center">
  <img src="https://github.com/Visivel/AnchorPing/blob/main/src/main/resources/assets/anchorping/icon.png?raw=true" width="200 alt="Ping Anchor icon">
</p>

> Warning: This is a new project that hasn't been reviewed by the most popular servers, i do not guarantee that you cannot get banned for using it, use at your own risk

An Anchor optimizer design for high ping players, when an Respawn Anchor is placed down, exploded, then another anchor placed, glowstone interacted and exploded again, it can cause the glowstone to be placed as a block instead of interacting the anchor, here's an example:


## Before
![before](/files/before_compressed.gif)

## After
![after](/files/after_compressed.gif)

# How does this work?

The player place down an anchor, interact with the anchor by placing an glowstone, that glowstone stay in a cache until the anchor sync with the server, then, the glowstone that was in cache gets interacted with the syncronized anchor, in that way, prevents the glowstone being placed as a block.
