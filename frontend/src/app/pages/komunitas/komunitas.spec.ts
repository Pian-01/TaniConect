import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Komunitas } from './komunitas';

describe('Komunitas', () => {
  let component: Komunitas;
  let fixture: ComponentFixture<Komunitas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Komunitas],
    }).compileComponents();

    fixture = TestBed.createComponent(Komunitas);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
