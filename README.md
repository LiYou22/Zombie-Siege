# Zombie-Siege

A retro 2D Java game. Lure zombies onto bombs and reach the exit before they catch you.

![Zombie Siege gameplay showing the player dodging zombies, setting three bombs, and reaching the exit](assets/gameplay.gif)

## Run locally

Install **JDK 17** and Git, then run these commands in a terminal on macOS or Linux:

```bash
git clone https://github.com/LiYou22/Zombie-Siege.git
cd Zombie-Siege

mkdir -p .build/classes
curl -fL https://algs4.cs.princeton.edu/code/algs4.jar -o .build/algs4.jar
javac -encoding UTF-8 -cp .build/algs4.jar -d .build/classes -sourcepath src src/core/Main.java
java -cp ".build/classes:.build/algs4.jar" core.Main
```

On Windows, use Git Bash and change the `:` in the final classpath to `;`.
Launch the game from the repository root so it can find the sprites in `src/pics/`.

## Controls

- **New game** — Press `N`, type a numeric seed such as `12345`, then press `S`.
- **Move** — `W`, `A`, `S`, `D`
- **Place a bomb** — `J`
- **Toggle the map** — `M`
- **Save and quit** — Type `:q`. Press `L` on the main menu to resume.
