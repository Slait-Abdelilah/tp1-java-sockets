$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    & mvn test
    if ($LASTEXITCODE -ne 0) { throw 'Echec de compilation Maven.' }
    & java '-Dfile.encoding=UTF-8' -cp 'target/classes;target/test-classes' tp.VerificationIntegration
    if ($LASTEXITCODE -ne 0) { throw 'Echec de verification des echanges.' }
}
finally {
    Pop-Location
}
