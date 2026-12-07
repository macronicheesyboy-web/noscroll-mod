No Scroll - Fabric 1.21.11

BUILD
1. Easiest: generate a blank project at https://fabricmc.net/develop/template (1.21.11, Yarn, Java 21),
   then copy over this project's src/ folder plus build.gradle / gradle.properties
   (or just fix the versions in gradle.properties to what the generator gives you).
2. Run:  ./gradlew build   (needs JDK 21)
3. Jar is in build/libs/noscroll-1.0.0.jar (not the -sources one).
4. Put it in .minecraft/mods with Fabric API + Mod Menu.

Config also lives in .minecraft/config/noscroll.json
