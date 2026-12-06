#!/bin/sh
# Downloads fresh offices from kurs.kz and publishes them to the "data" branch.
# The app reads: https://raw.githubusercontent.com/xlmtvv/rateradar-kz/data/api/v1/offices.json
# Run from the project folder:  sh backend/publish.sh
set -e

python3 backend/update_offices.py

cd public
rm -rf .git
git init -q -b data
git add api
git -c user.name="RateRadar backend" -c user.email="rateradar@users.noreply.github.com" \
    commit -q -m "Update exchange offices"
git push -q -f "${REPO_URL:-https://github.com/xlmtvv/rateradar-kz.git}" data
echo "Published to the data branch"
