"""`python3 -m referentiel [dossier]` : contrôle le référentiel d'aliments (referentiel/ par défaut)."""

import sys

from referentiel.controle import main

sys.exit(main(sys.argv[1:]))
