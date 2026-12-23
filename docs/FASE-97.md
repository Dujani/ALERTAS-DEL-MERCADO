# Fase 97 MLC hasta verde

- Causa verificada run 51218977234: TVM+MLC compilaron, verificar pareja
  fallo al importar tvm por ModuleNotFoundError: pytest
  (tvm_ffi.testing lo exige). No fue el chip ni otros Snapdragon.
- Correccion: pytest en dependencias del workflow, tvm-ffi del propio
  checkout al final, cache v3 reutilizada, trigger rama fase97-mlc-verde.
- Alternativas si package falla: otra version estable, otro modelo chico,
  ajustes; sin fingir inferencia, llama.cpp sigue.
- v1.1.82 Alfa vc99. Pendiente comprobacion RedMagic.
