import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class indicative {
  readonly countries = [
    { name: 'Sénégal', code: '+221' },
    { name: 'Côte d’Ivoire', code: '+225' },
    { name: 'Mali', code: '+223' },
    { name: 'Burkina Faso', code: '+226' },
    { name: 'Ghana', code: '+233' },
    { name: 'Nigeria', code: '+234' },
    { name: 'Guinée', code: '+224' },
    { name: 'Sierra Leone', code: '+232' },
    { name: 'Libéria', code: '+231' },
    { name: 'Cap-Vert', code: '+238' },
    { name: 'Togo', code: '+228' },
    { name: 'Bénin', code: '+229' },
    { name: 'Niger', code: '+227' },
    { name: 'Gambie', code: '+220' },
    { name: 'Guinée-Bissau', code: '+245' },
    { name: 'Sao Tomé-et-Principe', code: '+239' },
    { name: 'Mauritanie', code: '+222' },
    { name: 'Cameroun', code: '+237' },
    { name: 'République centrafricaine', code: '+236' },
    { name: 'Tchad', code: '+235' },
    { name: 'Congo-Brazzaville', code: '+242' },
    { name: 'Congo-Kinshasa', code: '+243' },
    { name: 'Gabon', code: '+241' },
    { name: 'Guinée équatoriale', code: '+240' },
  ];
}
