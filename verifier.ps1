$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    & mvn test dependency:copy-dependencies '-DincludeScope=test'
    if ($LASTEXITCODE -ne 0) { throw 'Echec de compilation Maven.' }
    & java '-Dfile.encoding=UTF-8' -cp 'target/classes;target/test-classes' tp.tp1.VerificationCollections
    if ($LASTEXITCODE -ne 0) { throw 'Echec de verification du TP1.' }
    & java '-Dfile.encoding=UTF-8' -cp 'target/classes;target/test-classes' tp.tp2.VerificationFichiers
    if ($LASTEXITCODE -ne 0) { throw 'Echec de verification du TP2.' }
    & java '-Dfile.encoding=UTF-8' '-Djava.awt.headless=true' -cp 'target/classes;target/test-classes' tp.tp3.VerificationSwing
    if ($LASTEXITCODE -ne 0) { throw 'Echec de verification du TP3.' }
    & java '-Dfile.encoding=UTF-8' '-Djava.awt.headless=true' -cp 'target/classes;target/test-classes;target/dependency/*' tp.tp4.VerificationJdbc
    if ($LASTEXITCODE -ne 0) { throw 'Echec de verification du TP4.' }
    & java '-Dfile.encoding=UTF-8' -cp 'target/classes;target/test-classes' tp.VerificationIntegration
    if ($LASTEXITCODE -ne 0) { throw 'Echec de verification des echanges.' }
    & java '-Dfile.encoding=UTF-8' -cp 'target/classes;target/test-classes' tp.tp6.VerificationMultithreading
    if ($LASTEXITCODE -ne 0) { throw 'Echec de verification du multithreading.' }
    & java '-Dfile.encoding=UTF-8' -cp 'target/classes;target/test-classes' tp.tp5.VerificationRmi
    if ($LASTEXITCODE -ne 0) { throw 'Echec de verification de RMI.' }
}
finally {
    Pop-Location
}
