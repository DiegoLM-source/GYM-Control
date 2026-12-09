import { CommonModule } from '@angular/common'; import { Component, OnInit, inject } from '@angular/core'; import { FormsModule } from '@angular/forms'; import { Entrenador, EntrenadorService } from '../../services/entrenador'; import { AuthService } from '../../services/auth';
@Component({ selector:'app-entrenadores', standalone:true, imports:[CommonModule, FormsModule], templateUrl:'./entrenadores.html', styleUrl:'./entrenadores.scss' })
export class EntrenadoresComponent implements OnInit {
  private service = inject(EntrenadorService); private auth = inject(AuthService); entrenadores: Entrenador[] = []; formulario = this.nuevo(); busqueda = ''; modal = false; cargando = false; guardando = false; error = ''; mensaje = '';
  get esAdministrador(): boolean { return this.auth.currentUser()?.rol === 'ADMINISTRADOR'; }
  ngOnInit(): void { this.cargar(); }
  nuevo(): Entrenador { return { nombre:'', apellido:'', documento:'', correo:'', telefono:'', especialidad:'', activo:true }; }
  cargar(): void { this.cargando = true; this.service.listar().subscribe({ next: data => { this.entrenadores = data ?? []; this.cargando = false; }, error: () => { this.error = 'No fue posible cargar los entrenadores.'; this.cargando = false; } }); }
  get filtrados(): Entrenador[] { const q = this.busqueda.trim().toLowerCase(); return this.entrenadores.filter(e => !q || `${e.nombre} ${e.apellido} ${e.documento} ${e.especialidad}`.toLowerCase().includes(q)); }
  abrir(e?: Entrenador): void { this.formulario = e ? { ...e } : this.nuevo(); this.error = ''; this.modal = true; }
  cerrar(): void { if (!this.guardando) this.modal = false; }
  guardar(): void { if (!this.formulario.nombre.trim() || !this.formulario.apellido.trim() || !this.formulario.documento.trim() || !this.formulario.especialidad.trim()) { this.error = 'Completa nombre, apellido, documento y especialidad.'; return; } this.guardando = true; this.error = ''; const op = this.formulario.id ? this.service.actualizar(this.formulario.id, this.formulario) : this.service.crear(this.formulario); op.subscribe({ next: () => { this.guardando = false; this.modal = false; this.mensaje = 'Entrenador guardado.'; this.cargar(); }, error: err => { this.guardando = false; this.error = err.error?.detail || err.error?.message || 'No fue posible guardar el entrenador.'; } }); }
  eliminar(e: Entrenador): void { if (!e.id || !window.confirm(`¿Eliminar a ${e.nombre} ${e.apellido}?`)) return; this.service.eliminar(e.id).subscribe({ next: () => { this.mensaje = 'Entrenador eliminado.'; this.cargar(); }, error: err => { this.error = err.error?.detail || 'No fue posible eliminar el entrenador.'; } }); }
}
