"""GitHub Actions entry point for folder and ZIP builds."""
import os
import tempfile
from pathlib import Path
from zipfile import ZipFile

from builder import build


def main():
    root = Path.cwd().resolve()
    source = (root / os.environ["SOURCE"]).resolve()
    source.relative_to(root)
    temp = Path(os.environ["RUNNER_TEMP"])
    with tempfile.TemporaryDirectory(dir=temp) as work:
        if source.is_file() and source.suffix.lower() == ".zip":
            with ZipFile(source) as archive:
                archive.extractall(work)
            wrappers = list(Path(work).rglob("gradlew"))
            if len(wrappers) != 1:
                raise ValueError("ZIP должен содержать один проект с файлом gradlew.")
            source = wrappers[0].parent
        print(build(source, temp / "mod-result", os.environ["MC_VERSION"],
                    os.environ["LOADER"], lambda line: print(line, end="", flush=True)))


if __name__ == "__main__":
    main()
