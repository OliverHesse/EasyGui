# Changelog

## 3.0.0 - 2026-12-16

For Minecraft 26.1.2 (NeoForge). Lists everything that changed since 2.1.

This release rewrites how elements are positioned, layered and culled, and rebuilds `EasyLabel`. **It is not compatible with 2.1**: most mods using EasyGui need changes to compile. New to the library? Start with [GETTING_STARTED.md](GETTING_STARTED.md).

### Breaking changes

#### Moved and renamed

| 2.1 | 3.0.0 |
|---|---|
| `gui.UIFrame` | `gui.frame.UIFrame` |
| package `gui.overaly` | `gui.overlay` |
| `PositioningRules.START` / `CENTER` / `END` | `PositioningRule.START` / `CENTER` / `END` (in `gui.layout`) |
| `PositioningContexts.ABSOLUTE` / `FIXED` | `PositioningContext.ABSOLUTE` / `FIXED` (in `gui.layout`) |
| `element.getPositioning().setX(x)` / `setY(y)` | `element.setX(x)` / `setY(y)` / `setPosition(x, y)` |
| `getPositioning().setXPositioningRule(rule)` / `setYPositioningRule(rule)` | `setPositioningRuleX(rule)` / `setPositioningRuleY(rule)` |
| `getPositioning().setPositioningRule(rule)` | `setPositioningRule(rule)` or `setPositioningRules(xRule, yRule, maintainRawPosition)` |
| `getPositioning().setPositioningContext(context)` | `setPositioningContext(context)` |
| `setPositioning(positioning, transferCoordinates)`, `setTransform(transform)` | removed, use the setters on the element |
| `getTransform().setScale(scale)` | `setScale(scale)` or `setScale(x, y)` |
| `getTransform().setUseScale(true)` | removed, the scale is always used |
| `getTransform().setZRotation(degrees)` | `setRotation(radians)` |
| `setZIndex` / `getZIndex` | `setLayer` / `getLayer` |
| `getTotalZIndex` | `getGlobalLayer` |
| `setShouldCull` / `shouldCull` | `setCullable` / `isCullable` |
| `renderTick(graphics, mouseX, mouseY, partialTick)` | `tick(mouseX, mouseY, partialTick)` |
| `onRemove()` | `onRemoved()` |
| `getGlobalPoint()` / `getGlobalCornerPoint()` | `getTransform().globalPosition()` / `globalCorner()` |
| `getPositioningMatrix()` | `getTransform().getPositionMatrix()` |
| `getCompletePositioningMatrix()` | `getTransform().getGlobalPositionMatrix()` |
| `globalToLocalPositionPoint(x, y)` | `getTransform().localPoint(point)` |
| `isPointBounded(double, double)` | `isPointBounded(int, int)` |
| `EasyTooltip`, `UIFrame.setTooltip`, `createTooltipAtPosWithScale` | `UIFrame.setTooltipForNextFrame(pose, tooltip)` |

`EasyTooltip` was removed for now. A new tooltip system is planned, see [Plans.md](Plans.md).

#### EasyLabel

| 2.1 | 3.0.0 |
|---|---|
| `EasyLabel.TextPositionRule` | `PositioningRule` |
| `setFitWidth(true)` / `setFitHeight(true)` | `setAutoWidth()` / `setAutoHeight()` |
| `setUseMaxWidth(false)` / `setUseMaxHeight(false)` | `clearMaxWidth()` / `clearMaxHeight()` |
| `getLineHeight()` returns `int` | returns `float` |
| `getLines()` returns `Collection` | returns `List` |

#### Same idea, different behaviour

- **Rotation** is in radians around the top left corner. It was in degrees around the centre.
- **Changing a positioning rule** keeps x and y, and measures them with the new rule. They used to be reset to 0. Pass `maintainRawPosition = true` to keep the element in the same place instead.
- **`tick`** replaces `renderTick`, but it does not get the graphics: draw in `render`. All elements are ticked before any of them is rendered.
- **Render order** is decided by layers across the whole frame, not only between siblings. `run`, `runChildren`, `getPriorityOrderedChildren` and `getHighestPriorityChildWithBoundedPoint` were removed from `RenderableElement`.
- **Transforms are read only** through `getTransform()`. Change them with the setters on the element, which also update everything inside it.
- **Custom positioning rules** implement `getValue` and `getRawValue`, which get the size they are relative to and are used for both axes. **Custom positioning contexts** must also supply a layer, width and height.
- **Labels** no longer cull their contents by default. A hard width or height now ignores the max, and scale to fit can also make text larger.

### Added

- **Layers** for the whole frame: an element's layer is relative to its parent, or to the frame with `PositioningContext.FIXED`.
- **Culling**: `setCullable(true)` limits everything inside an element to its area, for both drawing and the mouse. Nested areas are combined.
- `batchTransform` to make several transform changes with a single update and event.
- Separate x and y scale, and `moveBy`, which moves right and down under any positioning rule.
- `EasyContainer`: groups elements, with an optional background.
- `EasyImage`: shows a texture.
- `IPaint`: reusable backgrounds, with built-in colours, gradients and repeating textures.
- `EasyLabel.builder(frame)`, with minimum sizes next to the existing maximum sizes.
- `KEY_HELD_EVENT` and `GLOBAL_KEY_HELD_EVENT`, which run every client tick while a key is down. `EasyKeyEvent.getHeldTicks()` gives how long it has been held.
- `ELEMENT_ADDED_EVENT` and `ELEMENT_REMOVED_EVENT`.
- `RegisterEasyOverlaysEvent`, for registering overlays at the right moment without needing an event priority.
- Overlays now get key events, and global mouse press, release and scroll events, while no screen is open.
- `removeChild`, `setFocusable`, `isActiveInTree`, `isVisibleInTree`, `EventHelper.getClosestListener` and `EasyOverlayHandler.getFrames`.
- `UIFrame.setTooltipForNextFrame`, which draws a tooltip on top of everything while keeping its scale.
- `UIFrame.getElementAt`, which returns the topmost element at a point, and `UIFrame.isOutside`, which can be overridden to decide where a click drops the carried item.

### Changed

- Key events go to the focused element. They used to go to the hovered one.
- `EasyButton` and `EasyDraggableElement` also react to clicks on elements inside them, such as a label on a button.
- A drag continues while the mouse is ahead of the element or over something else.
- Hiding or deactivating an element also stops everything inside it from being hovered or clicked.
- Adding an element that already has a parent moves it to the new one.
- Overlays only react to mouse movement while the mouse is free and no screen is open.

### Fixed

- Setting a scale had no effect.
- Elements could not lose focus with `setFocused(false)`.
- Buttons and draggable elements could stay hovered or pressed after the mouse left or was released elsewhere.
- Keys and mouse buttons could stay pressed when a screen was closed.
- Capture listeners on the target of an event ran twice, and cancelling an event on its target did not stop it from bubbling.
- Hovering did not account for rotated elements or culled areas.
- Removed elements could still be found by id or class.
- A frame without a root element crashed.
- Custom overlays were still shown while the HUD was hidden with F1.
- Slots, highlights and carried items in container screens could disturb the drawing of everything after them.
- Item tooltips in container screens ignored the scale of their slot.
- Clicking a background or a button in a container screen dropped the carried item, and clicking in the top left corner of the screen did not.
- Slots without a linked element could still be hovered and clicked in the top left corner of the screen, although they are not drawn.
- Scrolling over a bundle in a container screen did not select an item in it.

### Removed

- The old published builds in `mcmodsrepo` are no longer part of the repository.
