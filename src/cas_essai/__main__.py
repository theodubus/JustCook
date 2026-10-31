"""`python3 -m cas_essai [dossier...]` : vérifie les cas d'essai (docs/specs par défaut)."""

import sys

from cas_essai.verificateur import main

sys.exit(main(sys.argv[1:]))
