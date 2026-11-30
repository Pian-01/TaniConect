import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HargaKomoditas } from './harga-komoditas';

describe('HargaKomoditas', () => {
  let component: HargaKomoditas;
  let fixture: ComponentFixture<HargaKomoditas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HargaKomoditas],
    }).compileComponents();

    fixture = TestBed.createComponent(HargaKomoditas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
