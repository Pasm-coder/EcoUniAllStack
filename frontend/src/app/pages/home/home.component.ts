
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent {

  materials = [
    {
      name: 'Plástico',
      icon: '♻️',
      description: 'Botellas y envases de plástico reciclable.'
    },
    {
      name: 'Papel',
      icon: '📄',
      description: 'Periódicos, revistas y papel limpio.'
    },
    {
      name: 'Cartón',
      icon: '📦',
      description: 'Cajas y empaques de cartón limpio.'
    },
    {
      name: 'Vidrio',
      icon: '🍾',
      description: 'Botellas y frascos de vidrio reciclable.'
    },
    {
      name: 'Metales',
      icon: '🥫',
      description: 'Latas de aluminio y metales aprovechables.'
    }
  ];

  steps = [
    {
      number: '01',
      icon: '📍',
      title: 'Encuentra un punto de reciclaje',
      description: 'Descubre empresas recicladoras y puntos de recolección.'
    },
    {
      number: '02',
      icon: '♻️',
      title: 'Recicla tus materiales',
      description: 'Clasifica tus residuos y entrega los materiales aprovechables.'
    },
    {
      number: '03',
      icon: '🎁',
      title: 'Obtén recompensas',
      description: 'Acumula puntos y canjéalos por las recompensas disponibles.'
    }
  ];
}
