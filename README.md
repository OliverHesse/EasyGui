# Easy GUI

A client-side library mod for NeoForge that makes it easier to build GUIs.

- **Hierarchical Element model**, elements positioned based on a position context, by default a parent element
- **Built-in elements**: containers, labels, images, buttons and draggable elements
- **Events** for the mouse, keyboard and elements, which bubble up the tree like on a web page
- **Culling**, for scrollable areas
- **Overlays**,quickly add new ones or replace vanilla ones

## Documentation

- [Getting started](GETTING_STARTED.md): installation, your first screen and how everything works
- [Changelog](CHANGELOG.md)
- [Plans](Plans.md)

## Installation

**Players:** download the mod from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/easygui) or [Modrinth](https://modrinth.com/mod/easygui). It is only needed on the client.

**Mod developers:** add it with JitPack in your `build.gradle`:

```gradle
repositories {
    maven { url 'https://jitpack.io/' }
}

dependencies {
    implementation 'com.github.OliverHesse:EasyGui:{ver}'
}
```
Replace {ver} with a version tag from the changelog

Then follow the [getting started guide](GETTING_STARTED.md#installation)
## Help

If you run into a problem or have a question, [open an issue](https://github.com/OliverHesse/EasyGui/issues) or contact me directly.

## License

All rights reserved. You can use the mod in modpacks and as a dependency of your own mods, as long as you give credit. See [LICENSE.md](LICENSE.md) for the details.
