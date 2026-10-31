"""`python3 -m banc_ia verifier|noter ...` : voir banc_ia.lanceur."""

import sys

from banc_ia.lanceur import main

sys.exit(main(sys.argv[1:]))
