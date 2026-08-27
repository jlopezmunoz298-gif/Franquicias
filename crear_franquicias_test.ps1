# Script para crear franquicias de prueba
# Ejecutar después de: docker compose up --build

$baseUrl = "http://localhost:8080"

Write-Host "🚀 Creando franquicias de prueba..." -ForegroundColor Cyan
Write-Host "URL base: $baseUrl`n" -ForegroundColor Gray

# Crear franquicia 1
Write-Host "[1/3] Creando McDonald's..." -ForegroundColor Yellow
try {
    $response1 = Invoke-WebRequest -Uri "$baseUrl/franquicias" `
        -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body '{"nombre":"McDonald'"'"'s"}' `
        -ErrorAction Stop
    
    $data1 = $response1.Content | ConvertFrom-Json
    $id1 = $data1.id
    Write-Host "✅ Franquicia creada: $($data1.nombre)" -ForegroundColor Green
    Write-Host "   ID: $id1`n" -ForegroundColor Gray
} catch {
    Write-Host "❌ Error: $_" -ForegroundColor Red
    exit 1
}

# Crear franquicia 2
Write-Host "[2/3] Creando Subway..." -ForegroundColor Yellow
try {
    $response2 = Invoke-WebRequest -Uri "$baseUrl/franquicias" `
        -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body '{"nombre":"Subway"}' `
        -ErrorAction Stop
    
    $data2 = $response2.Content | ConvertFrom-Json
    $id2 = $data2.id
    Write-Host "✅ Franquicia creada: $($data2.nombre)" -ForegroundColor Green
    Write-Host "   ID: $id2`n" -ForegroundColor Gray
} catch {
    Write-Host "❌ Error: $_" -ForegroundColor Red
    exit 1
}

# Crear franquicia 3
Write-Host "[3/3] Creando Pizza Hut..." -ForegroundColor Yellow
try {
    $response3 = Invoke-WebRequest -Uri "$baseUrl/franquicias" `
        -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body '{"nombre":"Pizza Hut"}' `
        -ErrorAction Stop
    
    $data3 = $response3.Content | ConvertFrom-Json
    $id3 = $data3.id
    Write-Host "✅ Franquicia creada: $($data3.nombre)" -ForegroundColor Green
    Write-Host "   ID: $id3`n" -ForegroundColor Gray
} catch {
    Write-Host "❌ Error: $_" -ForegroundColor Red
    exit 1
}

# Agregar sucursales a la primera franquicia
Write-Host "Agregando sucursales a McDonald's..." -ForegroundColor Yellow
try {
    $responseSuccursal = Invoke-WebRequest -Uri "$baseUrl/franquicias/$id1/sucursales" `
        -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body '{"nombre":"Sucursal Centro"}' `
        -ErrorAction Stop
    
    $dataSuccursal = $responseSuccursal.Content | ConvertFrom-Json
    Write-Host "✅ Sucursal agregada: $($dataSuccursal.nombre)`n" -ForegroundColor Green
} catch {
    Write-Host "⚠️  Error al agregar sucursal: $_`n" -ForegroundColor Yellow
}

# Verificar que se crearon
Write-Host "Verificando franquicias creadas..." -ForegroundColor Yellow
try {
    $getAllResponse = Invoke-WebRequest -Uri "$baseUrl/franquicias" `
        -Method GET `
        -ErrorAction Stop
    
    $franquicias = $getAllResponse.Content | ConvertFrom-Json
    Write-Host "✅ Total de franquicias: $($franquicias.Count)`n" -ForegroundColor Green
    
    $franquicias | ForEach-Object {
        $numSucursales = if ($_.sucursales) { $_.sucursales.Count } else { 0 }
        Write-Host "   - $($_.nombre) (Sucursales: $numSucursales)" -ForegroundColor Cyan
    }
} catch {
    Write-Host "❌ Error al verificar: $_" -ForegroundColor Red
}

Write-Host "`n✅ ¡Listo! Actualiza el navegador en http://localhost:8080" -ForegroundColor Green
