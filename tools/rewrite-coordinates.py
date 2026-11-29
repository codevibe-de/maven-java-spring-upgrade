"""Writes out parent coordinates and sibling versions for OpenRewrite, or removes them again.

OpenRewrite (rewrite-maven-plugin 6.46) parses POMs itself and does not understand the
inference of POM model 4.1.0: `<parent/>` without coordinates and sibling dependencies
without `<version>` fail with "POM is missing a required coordinate".

    python3 tools/rewrite-coordinates.py add .
    ./mvnw org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run ...
    python3 tools/rewrite-coordinates.py remove .
"""
import pathlib
import re
import sys

mode, root = sys.argv[1], pathlib.Path(sys.argv[2])
PARENT = ("<parent>\n        <groupId>de.codevibe.pizza</groupId>\n        <artifactId>pizza-parent</artifactId>\n"
          "        <version>1.0.0-SNAPSHOT</version><!--rw-->\n    </parent>")
VERSION = "<version>1.0.0-SNAPSHOT</version><!--rw-->"
for pom in root.glob("pizza-*/pom.xml"):
    text = pom.read_text()
    if mode == "add":
        text = text.replace("<parent/>", PARENT, 1)
        text = re.sub(r"(<groupId>de\.codevibe\.pizza</groupId>\s*<artifactId>pizza-(?:common|importer)</artifactId>)"
                      r"(?!\s*<version>)", r"\1\n            " + VERSION, text)
    else:
        text = text.replace(PARENT, "<parent/>")
        text = re.sub(r"\n\s*" + re.escape(VERSION), "", text)
    pom.write_text(text)
