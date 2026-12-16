# Getting started

This guide is for EasyGui 3.0.0 on Minecraft 26.1.2 with NeoForge. If you are updating from 2.1, read the [changelog](CHANGELOG.md) as well.

1. [Installation](#installation)
2. [How it fits together](#how-it-fits-together)
3. [Your first screen](#your-first-screen)
4. [Positioning](#positioning)
5. [Built-in elements](#built-in-elements)
6. [Making your own element](#making-your-own-element)
7. [Events](#events)
8. [Culling and scrolling](#culling-and-scrolling)
9. [Tooltips](#tooltips)
10. [Overlays](#overlays)
11. [Inventory screens](#inventory-screens)
12. [Common mistakes](#common-mistakes)

## Installation

Add JitPack and EasyGui to your `build.gradle`:

```gradle
repositories {
    maven { url 'https://jitpack.io/' }
}

dependencies {
    implementation 'com.github.OliverHesse:EasyGui:3.0.0'
}
```

Then declare the dependency in your `neoforge.mods.toml`, with your own mod id in the first line:

```toml
[[dependencies.your_mod_id]]
    modId="easy_gui"
    type="required"
    versionRange="[3.0.0,)"
    ordering="AFTER"
    side="CLIENT"
```

EasyGui is client-side only, so only use its classes from your client code.

## How it fits together

- An **element** (`RenderableElement`) is anything in your GUI: a button, a label, a panel. Elements can contain other elements, which makes a tree.
- A **frame** (`UIFrame`) owns one GUI. It holds the root element and takes care of drawing, input, focus and tooltips.
- A **host** shows a frame:

| Host | Use it for |
|---|---|
| `EasyScreen` | normal screens |
| `EasyContainerScreen` | screens with item slots |
| an overlay, through `RegisterEasyOverlaysEvent` | things on the HUD |

The classes used in this guide are in these packages:

| Package (in `net.lucent.easygui`) | Classes |
|-----------------------------------|---|
| `screen`                          | `EasyScreen`, `EasyContainerScreen` |
| `gui`                             | `RenderableElement` |
| `gui.frame`                       | `UIFrame` |
| `gui.elements.built_in`           | `EasyContainer`, `EasyLabel`, `EasyImage`, `EasyButton`, `EasyDraggableElement`, `HealthBar` |
| `gui.layout`                      | `PositioningRule`, `PositioningContext` |
| `gui.paint`                       | `IPaint` |
| `gui.textures`                    | `TextureData`, `TextureDataSubsection` |
| `gui.events`                      | `EasyEvents`, `EventPhase` |
| `gui.events.type`                 | `EasyEvent`, `EasyMouseEvent`, `EasyKeyEvent` |
| `gui.overlay`                     | `RegisterEasyOverlaysEvent`, `EasyOverlayHandler`, `EasyOverlayPosition` |

## Your first screen

This makes a panel in the middle of the screen, with a title and a button that counts clicks.

`EasyButton` handles the clicking but has no size or look of its own, so start by making a button you can reuse:

```java
public class TextButton extends EasyButton {
    private final Runnable action;

    public TextButton(UIFrame frame, int x, int y, int width, int height, Component text, Runnable action) {
        super(frame, x, y);
        this.action = action;
        setShape(width, height);
        addChild(EasyLabel.builder(frame)
                .text(text)
                .color(0xFFFFFFFF)
                .size(width, height)
                .textPositioning(PositioningRule.CENTER, PositioningRule.CENTER)
                .build());
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, getWidth(), getHeight(), isHovered() ? 0xFF6A6A6A : 0xFF4A4A4A);
    }

    @Override
    public void onClick() {
        action.run();
    }
}
```

Then the screen itself:

```java
public class CounterScreen extends EasyScreen {
    private int clicks = 0;

    public CounterScreen() {
        super(Component.literal("Counter"));
        UIFrame frame = getUIFrame();

        // a 160x90 panel in the middle of the screen
        EasyContainer panel = new EasyContainer(frame, 0, 0, 160, 90);
        panel.setPositioningRule(PositioningRule.CENTER);
        panel.setPosition(-80, -45);
        panel.setBackground(IPaint.color(0xFF202020));

        EasyLabel label = EasyLabel.builder(frame)
                .text(Component.literal("Not clicked yet"))
                .color(0xFFFFFFFF)
                .position(0, 15)
                .width(160)
                .textPositioning(PositioningRule.CENTER, PositioningRule.START)
                .build();

        TextButton button = new TextButton(frame, 50, 55, 60, 20, Component.literal("Click me"), () -> {
            clicks++;
            label.setText(Component.literal("Clicks: " + clicks));
        });

        panel.addChild(label);
        panel.addChild(button);
        frame.setRoot(panel);
    }
}
```

Open it like any other screen, for example from a key mapping:

```java
Minecraft.getInstance().setScreen(new CounterScreen());
```

All colours are ARGB, so `0xFFFFFFFF` is solid white and `0x80000000` is half transparent black. The first two digits are the opacity: `0xFFFFFF` is invisible.

The game keeps running while the screen is open. Use `frame.setPauseGame(true)` to pause it in singleplayer.

## Positioning

### Rules

A positioning rule sets which edge of the parent x and y are measured from. The root element uses the frame, so the whole screen.

| Rule | x and y are measured from | Positive values go |
|---|---|---|
| `START` (default) | the left or top edge | right or down |
| `CENTER` | the middle | right or down |
| `END` | the right or bottom edge | **left or up** |

The position is always that of the **top left corner** of the element, so include its size:

```java
element.setShape(60, 20);

// in the middle of the parent
element.setPositioningRule(PositioningRule.CENTER);
element.setPosition(-30, -10);

// in the bottom right corner of the parent, with a margin of 5
element.setPositioningRule(PositioningRule.END);
element.setPosition(65, 25);
```

Use `setPositioningRuleX` and `setPositioningRuleY` to set each axis on its own. Elements stay in the right place when the window is resized. `moveBy(dx, dy)` always moves right and down, whichever rules are used.

### Contexts

By default an element is positioned relative to its parent (`PositioningContext.ABSOLUTE`). With `FIXED` it is relative to the frame instead, even if it is deep inside other elements:

```java
element.setPositioningContext(PositioningContext.FIXED);
```

### Layers

Higher layers are drawn on top and get the mouse first. An element's layer is added to that of its parent. Within a layer, children are above their parent, and later children are above earlier ones.

```java
element.setLayer(10);
```

### Scale and rotation

Both apply to the element and everything in it, starting from its top left corner. Rotation is in radians.

```java
element.setScale(1.5f);
element.setRotation((float) Math.toRadians(45));
```

### Several changes at once

Every change updates the element and everything in it. Group changes to do that only once:

```java
element.batchTransform(() -> {
    element.setPosition(10, 10);
    element.setScale(2);
    element.setLayer(5);
});
```

## Built-in elements

### EasyContainer

Groups elements, and can have a background. Backgrounds are `IPaint`s, which can be shared between elements:

```java
container.setBackground(IPaint.color(0xFF202020));
container.setBackground(IPaint.verticalGradient(0xFF303030, 0xFF101010));
container.setBackground(IPaint.horizontalGradient(0xFF303030, 0xFF101010));
container.setBackground(IPaint.pattern(texture)); // repeats the texture
container.setBackground((graphics, width, height) -> graphics.fill(2, 2, width - 2, height - 2, 0xFF202020));
container.setBackground(null); // no background
```

### EasyLabel

A label is as large as its text, unless you give it a size. Text that is too wide is wrapped:

```java
EasyLabel description = EasyLabel.builder(frame)
        .text(Component.translatable("gui.your_mod_id.description"))
        .color(0xFFFFFFFF)
        .position(10, 10)
        .maxWidth(120)
        .build();
```

| Option | Effect |
|---|---|
| `width`, `height`, `size` | a hard size, which ignores the min and max |
| `minWidth`, `maxWidth`, `minHeight`, `maxHeight` | limit the size, which otherwise follows the text |
| `textPositioning` | where the text is inside the label |
| `textScale` | the size of the text |
| `scaleToFit` | scales the text to fit the label's size instead of wrapping it |

Note that `positioningRules` places the label itself, while `textPositioning` places the text inside it. Everything in the builder can also be changed later, for example with `setText`.

### EasyImage

Shows a texture. `TextureData` is a whole image, `TextureDataSubsection` is a part of one:

```java
Identifier file = Identifier.fromNamespaceAndPath("your_mod_id", "textures/gui/icons.png");

// a whole image of 64x64
EasyImage whole = new EasyImage(frame, new TextureData(file, 64, 64));

// the 16x16 part at (32, 0) of that image
EasyImage icon = new EasyImage(frame, new TextureDataSubsection(file, 64, 64, 32, 0, 16, 16), 10, 10);
icon.setScale(2);
```

An image always has the size of its texture, so `setShape` does nothing. Use the scale instead.

### EasyButton and EasyDraggableElement

Both handle the mouse but have no size or look, so extend them like `TextButton` above. `EasyButton` calls `onClick`. `EasyDraggableElement` can be dragged with the left mouse button. Both have `isHovered()` and `isPressed()` for drawing.

## Making your own element

Extend `RenderableElement` and override what you need:

- `tick` runs every frame, before anything is drawn. Update your element here. Despite the name, it is not limited to 20 times per second.
- `render` draws the element. (0, 0) is its own top left corner: position, scale and rotation are already applied.

```java
public class ProgressBar extends RenderableElement {
    private float progress = 0;

    public ProgressBar(UIFrame frame, int x, int y, int width, int height) {
        super(frame, x, y);
        setShape(width, height);
    }

    /** @param progress from 0 to 1 */
    public void setProgress(float progress) {
        this.progress = Math.clamp(progress, 0f, 1f);
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, getWidth(), getHeight(), 0xFF000000);
        graphics.fill(0, 0, (int) (getWidth() * progress), getHeight(), 0xFF40C040);
    }
}
```

`mouseX` and `mouseY` are screen coordinates. To check if the mouse is over an element, use `isPointBounded(mouseX, mouseY)`.

A few things all elements have:

- `setVisible(false)` hides an element and everything in it, but it still ticks. `setActive(false)` also stops the ticking.
- `setId("my_id")` lets you find it again with `frame.getElementById("my_id")`.
- `addChild` and `removeChild` take effect in the next frame.

## Events

Add a listener with the name of an event from `EasyEvents`:

```java
element.addEventListener(EasyEvents.MOUSE_DOWN_EVENT, event -> {
    if (event instanceof EasyMouseEvent mouse && mouse.getMouseEvent().button() == InputConstants.MOUSE_BUTTON_LEFT) {
        // the left mouse button was pressed on this element, or on something inside it
    }
});
```

There are two kinds:

- **Targeted events**, such as `MOUSE_DOWN_EVENT`, go to the hovered element (or the focused one for keys) and then bubble up through its parents. That means a parent also gets the events of everything inside it. Check `event.getTarget() == element` if you don't want that, and use `event.setCanceled(true)` to stop the event from going further.
- **Global events**, such as `GLOBAL_MOUSE_DOWN_EVENT`, go to every element, wherever the mouse is.

To get an event before the elements inside do, pass `EventPhase.CAPTURE` as the third argument.

### Keys and focus

Targeted key events go to the focused element. Nothing is focused by default, so do that yourself:

```java
element.setFocusable(true);
element.addEventListener(EasyEvents.MOUSE_DOWN_EVENT, event -> element.setFocused(true));
element.addEventListener(EasyEvents.KEY_DOWN_EVENT, event -> {
    if (event instanceof EasyKeyEvent key && key.getKeyEvent().key() == InputConstants.KEY_RETURN) {
        // enter was pressed while this element is focused
    }
});
```

`KEY_HELD_EVENT` runs every client tick (20 times per second) while a key is down. `EasyKeyEvent.getHeldTicks()` gives how long it has been held.

## Culling and scrolling

`setCullable(true)` cuts off everything inside an element at its edges, for both drawing and the mouse. This is all you need for a scrolling list:

```java
public class ScrollPanel extends EasyContainer {
    private final EasyContainer content;
    private int offset = 0;

    public ScrollPanel(UIFrame frame, int x, int y, int width, int height, int contentHeight) {
        super(frame, x, y, width, height);
        setCullable(true);
        content = new EasyContainer(frame, 0, 0, width, contentHeight);
        addChild(content);
        addEventListener(EasyEvents.MOUSE_SCROLL_EVENT, event -> {
            if (event instanceof EasyMouseEvent mouse) scroll((int) (mouse.getScrollY() * 10));
        });
    }

    /** Add the things that should scroll to this */
    public EasyContainer getContent() {
        return content;
    }

    private void scroll(int amount) {
        int max = Math.max(0, content.getHeight() - getHeight());
        offset = Math.clamp(offset - amount, 0, max);
        content.setY(-offset);
    }
}
```

The cut off area is always an unrotated rectangle. For a rotated element it is the box around it. Elements with `PositioningContext.FIXED` are not cut off.

## Tooltips

Use `setTooltipForNextFrame` on the **frame**. It draws the tooltip on top of everything else:

```java
public class HelpButton extends TextButton {
    public HelpButton(UIFrame frame, int x, int y) {
        super(frame, x, y, 20, 20, Component.literal("?"), () -> {});
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!isHovered()) return;

        Component text = Component.literal("This is a tooltip");
        getUiFrame().setTooltipForNextFrame(new Matrix3x2f(), g -> g.tooltip(
                Minecraft.getInstance().font,
                List.of(ClientTooltipComponent.create(text.getVisualOrderText())),
                mouseX, mouseY,
                DefaultTooltipPositioner.INSTANCE,
                null));
    }
}
```

The matrix is applied before the tooltip is drawn. An empty one, as used here, means screen coordinates, which is what `mouseX` and `mouseY` are.

## Overlays

Overlays draw on the HUD while playing. Register them in `RegisterEasyOverlaysEvent`, which runs once while the game starts:

```java
@EventBusSubscriber(modid = "your_mod_id", value = Dist.CLIENT)
public class MyOverlays {

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterEasyOverlaysEvent event) {
        // a new overlay, above everything else
        UIFrame position = new UIFrame();
        position.setRoot(new PositionLabel(position));
        event.registerOverlay(
                Identifier.fromNamespaceAndPath("your_mod_id", "position"),
                EasyOverlayPosition.ABOVE_ALL(),
                position);

        // replaces the vanilla hearts with the built-in health bar
        UIFrame health = new UIFrame();
        health.setRoot(new HealthBar(health));
        event.overrideVanillaOverlay(VanillaGuiLayers.PLAYER_HEALTH, health);
    }

    private static class PositionLabel extends EasyLabel {
        private PositionLabel(UIFrame frame) {
            super(frame);
            setTextColor(0xFFFFFFFF);
            setPosition(5, 5);
        }

        @Override
        public void tick(int mouseX, int mouseY, float partialTick) {
            super.tick(mouseX, mouseY, partialTick);
            Player player = Minecraft.getInstance().player;
            if (player != null) setText(Component.literal(player.blockPosition().toShortString()));
        }
    }
}
```

Don't create overlays in the constructor of your mod, since the game window doesn't exist yet. `FMLClientSetupEvent` is too late to register a new one. To change an overlay later, get its frame with `EasyOverlayHandler.getFrame(id)`.

Overlays are hidden with F1. They get key events, and global mouse press, release and scroll events, while no screen is open. Mouse events there have no position and can't be blocked from reaching the game, so use a screen for anything that should be clicked.

## Inventory screens

`EasyContainerScreen` works with a normal menu. An element with the id `slot_index_<n>` decides where slot `n` of the menu is, and whether it is visible.

Slots without an element are not drawn and can't be clicked.

Clicking where there is no element drops the item the player is holding, as in vanilla. An element that fills the whole screen, such as a root or a dark backdrop, doesn't count. Override `isOutside` in your `UIFrame` to change this.

In your menu, create every slot at **(0, 0)**. The position of the slot is added to that of the element, so anything else would move the item away from it:

```java
for (int i = 0; i < 9; i++) addSlot(new Slot(container, i, 0, 0));
for (int i = 0; i < 36; i++) addSlot(new Slot(playerInventory, i, 0, 0));
```

Then add an element for each slot. Items are 16x16:

```java
public class MyMenuScreen extends EasyContainerScreen<MyMenu> {

    public MyMenuScreen(MyMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        UIFrame frame = getUIFrame();

        EasyContainer panel = new EasyContainer(frame, 0, 0, 176, 110);
        panel.setPositioningRule(PositioningRule.CENTER);
        panel.setPosition(-88, -55);
        panel.setBackground(IPaint.color(0xFFC6C6C6));

        for (Slot slot : menu.slots) {
            int column = slot.index % 9;
            int row = slot.index / 9;
            EasyContainer slotElement = new EasyContainer(frame, 8 + column * 18, 10 + row * 18, 16, 16);
            slotElement.setBackground(IPaint.color(0xFF8B8B8B));
            slotElement.setId("slot_index_" + slot.index);
            panel.addChild(slotElement);
        }
        frame.setRoot(panel);
    }
}
```

Register it for your menu type in `RegisterMenuScreensEvent`, as you would with any other menu screen.

- Slots without an element are not drawn.
- Scale, rotation and culling of the element also apply to its item.
- Items are drawn after all elements, so an element can't cover them, whatever its layer is.

## Common mistakes

- **Nothing shows up.** Check that the frame has a root, that the colour has an opacity (`0xFF...`), and that buttons and containers have a size.
- **A centred element is off to the bottom right.** `CENTER` places its top left corner in the middle. Subtract half of its size.
- **An `END` element is off screen.** x and y have to be at least its width and height.
- **The layout is wrong after overriding `init()`.** Always call `super.init()` in your screen. It also handles resizing. In container screens, vanilla features such as scrolling through bundles also need it.
- **An overlay never appears.** Check that it is registered in `RegisterEasyOverlaysEvent`, and that the class has `value = Dist.CLIENT`. See [Overlays](#overlays).
- **Items are not where their slot element is.** Create the slots in the menu at (0, 0).
- **A child just added is missing from `getRenderableChildren()`.** Changes take effect in the next frame. `getChildren()` already includes new children.

Still stuck? [Open an issue](https://github.com/OliverHesse/EasyGui/issues) or contact me directly.
