$ErrorActionPreference = "Stop"
if ((git status --porcelain).Length -gt 0) { throw "Hay cambios locales sin guardar. Haga commit/stash antes de sincronizar." }
git fetch origin
if ($LASTEXITCODE -ne 0) { throw "Fallo git fetch" }
git switch develop
if ($LASTEXITCODE -ne 0) { throw "No existe develop local. Ejecute: git switch -c develop --track origin/develop" }
git pull --ff-only origin develop
if ($LASTEXITCODE -ne 0) { throw "No se pudo hacer fast-forward" }
